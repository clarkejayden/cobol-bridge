"""Differential testing: run COBOL and Java on the same inputs and compare outputs.

The COBOL program is the oracle. Its outputs are computed once per program
(the *baseline*); any case on which COBOL itself fails is dropped and counted
rather than scored. A Java translation then passes only if it matches the
baseline on every remaining case.

For programs that use files, each case runs in its own fresh directory holding
the input files; every output file the program declares is appended to stdout
as a labelled section (``=== NAME ===``), so one comparison covers all output.
"""

from __future__ import annotations

import itertools
import shutil
from dataclasses import dataclass, field
from enum import StrEnum

from cobol_bridge.inputs.generator import TestCase
from cobol_bridge.pipeline.checks import floating_point_violations
from cobol_bridge.pipeline.compare import compare
from cobol_bridge.pipeline.fixes import IMPORTS, PROSE, fix_imports, fix_prose
from cobol_bridge.sandbox.programs import Compiled, compile_cobol, compile_java
from cobol_bridge.sandbox.runner import ExecResult, workspace
from cobol_bridge.sandbox.toolchain import Toolchain

MAX_TIMEOUTS = 2  # stop running a translation after this many timed-out cases
MAX_COMPILE_ERROR_LINES = 40
MAX_FILE_BYTES = 1_000_000
CLASS_NOT_FOUND = b"Could not find or load main class"
_case_dirs = itertools.count(1)


class Stage(StrEnum):
    """How far a translation got; ``PASSED`` means every case matched."""

    NO_CODE = "no_code"
    STATIC = "static_check"
    COMPILE = "compile"
    RUN = "run"
    PASSED = "passed"


class CobolError(RuntimeError):
    """The original COBOL program could not be compiled; nothing to compare against."""


@dataclass(frozen=True)
class Baseline:
    cases: list[TestCase]
    outputs: dict[str, bytes]
    dropped: list[str]
    output_files: tuple[str, ...] = ()  # files the program writes, compared too


@dataclass(frozen=True)
class CaseResult:
    name: str
    stdin: bytes
    passed: bool
    kind: str  # pass | mismatch | runtime_error | timeout | skipped
    detail: str = ""
    shown: str = ""  # the input as described to the model (TestCase.describe)
    has_files: bool = False
    actual: bytes = b""  # what the translation produced (stdout + output files)


@dataclass
class VerifyResult:
    stage: Stage
    static_violations: list[str] = field(default_factory=list)
    compile_errors: str = ""
    cases: list[CaseResult] = field(default_factory=list)
    java: str | None = None  # the code verified, after any harness fixes
    fixes_applied: list[str] = field(default_factory=list)  # what each fix changed
    stage_before_fixes: str = ""  # where the unfixed code stopped, when a fix changed it
    harness_reruns: list[str] = field(default_factory=list)  # cases re-run after a harness fault

    @property
    def compile_ok(self) -> bool:
        return self.stage in (Stage.RUN, Stage.PASSED)

    @property
    def passed(self) -> int:
        return sum(c.passed for c in self.cases)

    @property
    def total(self) -> int:
        return len(self.cases)

    def first_failure(self) -> CaseResult | None:
        return next((c for c in self.cases if not c.passed and c.kind != "skipped"), None)


def run_case(
    program: Compiled, case: TestCase, output_files: tuple[str, ...]
) -> tuple[ExecResult, bytes]:
    """Run one case; return the result and the bytes to compare (stdout + output files)."""
    if not case.files and not output_files:
        res = program.run(case.stdin)
        return res, res.stdout
    run_dir = program.ws.root / f"case-{next(_case_dirs)}"
    run_dir.mkdir()
    try:
        for name, data in case.files:
            (run_dir / name).write_bytes(data)
        res = program.run(case.stdin, cwd=run_dir)
        sections = [
            res.stdout if res.stdout.endswith(b"\n") or not res.stdout else res.stdout + b"\n"
        ]
        for name in output_files:
            path = run_dir / name
            if not path.is_file():
                sections.append(f"=== {name} (not created) ===\n".encode())
                continue
            with path.open("rb") as f:
                data = f.read(MAX_FILE_BYTES)
            sections.append(f"=== {name} ===\n".encode() + data)
        return res, b"".join(sections)
    finally:
        shutil.rmtree(run_dir, ignore_errors=True)


def cobol_baseline(
    source: str, cases: list[TestCase], tc: Toolchain, output_files: tuple[str, ...] = ()
) -> Baseline:
    """Compile the COBOL program and record its output for every case."""
    with workspace(tc.search_path()) as ws:
        outcome = compile_cobol(ws, tc, source)
        if outcome.program is None:
            raise CobolError(outcome.diagnostics)
        kept: list[TestCase] = []
        outputs: dict[str, bytes] = {}
        dropped: list[str] = []
        for case in cases:
            res, compared = run_case(outcome.program, case, output_files)
            if res.ok and not res.truncated:
                kept.append(case)
                outputs[case.name] = compared
            else:
                dropped.append(case.name)
    return Baseline(kept, outputs, dropped, output_files)


def _trim(text: str, max_lines: int) -> str:
    lines = text.strip().splitlines()
    if len(lines) > max_lines:
        lines = [*lines[:max_lines], f"... ({len(lines) - max_lines} more lines)"]
    return "\n".join(lines)


def verify_java(
    java: str | None,
    baseline: Baseline,
    tc: Toolchain,
    support: dict[str, str] | None = None,
    max_error_lines: int = MAX_COMPILE_ERROR_LINES,
    fixes: tuple[str, ...] = (),
) -> VerifyResult:
    """Static-check, compile and run a translation against the COBOL baseline.

    ``support`` files (e.g. the ``Pic`` helper) are compiled alongside but not
    static-checked: only the model's own code is. Enabled harness ``fixes``
    (see :mod:`cobol_bridge.pipeline.fixes`) may rewrite the code first; the
    result records what they changed and the stage the unfixed code reached.
    """
    if java is None:
        return VerifyResult(Stage.NO_CODE)
    applied: list[str] = []
    before = ""
    if PROSE in fixes:
        fixed, note = fix_prose(java)
        if note:
            applied.append(note)
            # Unfixed, the prose either tripped the floating-point check or failed javac.
            before = str(Stage.STATIC if floating_point_violations(java) else Stage.COMPILE)
            java = fixed

    def done(vr: VerifyResult) -> VerifyResult:
        vr.java, vr.fixes_applied, vr.stage_before_fixes = java, applied, before
        return vr

    violations = floating_point_violations(java)
    if violations:
        return done(VerifyResult(Stage.STATIC, static_violations=violations))
    with workspace(tc.search_path()) as ws:
        outcome = compile_java(ws, tc, java, support)
        if outcome.program is None and IMPORTS in fixes:
            fixed, note = fix_imports(java, outcome.diagnostics)
            if note:
                applied.append(note)
                before = before or str(Stage.COMPILE)
                java = fixed
                outcome = compile_java(ws, tc, java, support)
        if outcome.program is None:
            return done(
                VerifyResult(
                    Stage.COMPILE, compile_errors=_trim(outcome.diagnostics, max_error_lines)
                )
            )
        results: list[CaseResult] = []
        reruns: list[str] = []
        timeouts = 0
        for case in baseline.cases:

            def result(
                passed: bool, kind: str, detail: str = "", actual: bytes = b"", c: TestCase = case
            ) -> CaseResult:
                return CaseResult(
                    c.name, c.stdin, passed, kind, detail, c.describe(), bool(c.files), actual
                )

            if timeouts >= MAX_TIMEOUTS:
                results.append(result(False, "skipped"))
                continue
            res, compared = run_case(outcome.program, case, baseline.output_files)
            if _class_not_found(res) and not any("not found again" in r for r in reruns):
                # A harness failure, not the model's: once (step 2, LOAN) every case of a
                # compiled translation failed this way and a re-run matched 5. Recompile and
                # run the case again; record that it happened either way. If the class is
                # still missing (e.g. the model declared a package), stop retrying.
                outcome = compile_java(ws, tc, java, support)
                if outcome.program is None:  # pragma: no cover - compiled a moment ago
                    raise RuntimeError("javac failed on code that just compiled")
                res, compared = run_case(outcome.program, case, baseline.output_files)
                reruns.append(
                    f"{case.name}: main class not found; recompiled and re-ran: "
                    + ("not found again" if _class_not_found(res) else "ran")
                )
            if res.timed_out:
                timeouts += 1
                results.append(result(False, "timeout", "timed out"))
            elif res.returncode != 0:
                detail = f"exit code {res.returncode}\n" + _trim(
                    res.stderr.decode(errors="replace"), 15
                )
                results.append(result(False, "runtime_error", detail))
            else:
                cmp = compare(baseline.outputs[case.name], compared)
                kind = "pass" if cmp.match else "mismatch"
                results.append(result(cmp.match, kind, cmp.diff, b"" if cmp.match else compared))
    stage = Stage.PASSED if results and all(r.passed for r in results) else Stage.RUN
    return done(VerifyResult(stage, cases=results, harness_reruns=reruns))


def _class_not_found(res: ExecResult) -> bool:
    """The JVM could not find the compiled Main class: a harness fault, not the model's."""
    return res.returncode != 0 and CLASS_NOT_FOUND in res.stderr
