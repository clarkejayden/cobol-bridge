"""The explain -> translate -> verify -> repair loop for one program."""

from __future__ import annotations

import hashlib
import time
from collections.abc import Callable
from dataclasses import asdict, dataclass, field, replace
from datetime import UTC, datetime
from pathlib import Path
from typing import Any

from cobol_bridge.inputs.generator import generate_cases
from cobol_bridge.inputs.layout import Layout, output_layouts
from cobol_bridge.inputs.programio import ProgramIO, expand_copybooks, program_io
from cobol_bridge.llm import prompts
from cobol_bridge.llm.base import (
    GenerationAborted,
    GenerationParams,
    LLMProvider,
    LLMResponse,
    Message,
)
from cobol_bridge.pipeline.fixes import FLOAT_HINTS
from cobol_bridge.pipeline.focused import FOCUSED, FULL, focused_feedback
from cobol_bridge.pipeline.verify import (
    Baseline,
    Stage,
    VerifyResult,
    cobol_baseline,
    verify_java,
)
from cobol_bridge.sandbox.toolchain import Toolchain

Log = Callable[[str], None]
SAMPLE = "sample"
REPAIR_STRATEGIES = ("fresh", "replay", SAMPLE)


@dataclass(frozen=True)
class PipelineConfig:
    max_attempts: int = 3
    input_seed: int = 42
    n_random: int = 20
    params: GenerationParams = field(default_factory=GenerationParams)
    artifacts_dir: Path | None = None
    # How a failed attempt is sent back to the model:
    #   "fresh"  - a new conversation: the original request, the failing code quoted in
    #              the user message, and the feedback; sampled at repair_temperature
    #              with a different seed per attempt.
    #   "replay" - the Phase 1 behaviour: the failing answer replayed as the assistant's
    #              own turn, then the feedback, at the first attempt's settings.
    #   "sample" - no repair: every attempt is a new, independent answer to the original
    #              request, at the same settings as "fresh"; the best attempt (most cases
    #              matched) is the result, not the last.
    repair_strategy: str = "fresh"
    repair_temperature: float = 0.4
    # "base": the translation rules only; "examples": plus worked DISPLAY examples;
    # "helpers": plus the Pic helper class, compiled with the translation.
    prompt_variant: str = "base"
    # Deterministic harness fixes (pipeline.fixes): "imports", "prose", "float-hints".
    fixes: tuple[str, ...] = ()
    # How wrong output is reported in a repair (pipeline.focused): "full" shows the first
    # failing case's diff; "focused" names the most common problem, its line, columns and
    # COBOL field, and the cases that already match.
    feedback: str = FULL

    def attempt_params(self, attempt: int) -> GenerationParams:
        """Sampling settings for one attempt (repairs differ only under "fresh")."""
        if attempt == 1 or self.repair_strategy == "replay":
            return self.params
        return replace(
            self.params, temperature=self.repair_temperature, seed=self.params.seed + attempt - 1
        )


@dataclass
class AttemptRecord:
    attempt: int
    stage: str
    compile_ok: bool
    tests_passed: int
    tests_total: int
    failure: str  # short description of what went wrong, "" when passed
    repeated_code: bool  # the code is identical to the previous attempt's
    temperature: float
    seed: int
    prompt_tokens: int
    completion_tokens: int
    llm_latency_s: float
    fixes_applied: list[str] = field(default_factory=list)  # what harness fixes changed
    stage_before_fixes: str = ""  # where the model's own code stopped, if a fix changed it
    harness_reruns: list[str] = field(default_factory=list)  # cases re-run after a harness fault


@dataclass
class RunRecord:
    """One JSONL line: the outcome of translating one program in one run."""

    run_id: str
    timestamp: str
    program: str
    provider: str
    model: str
    temperature: float
    seed: int
    num_ctx: int
    max_attempts: int
    input_seed: int
    repair_strategy: str = "replay"
    repair_temperature: float = 0.0
    prompt_variant: str = "base"
    corpus: str = "corpus"  # the directory the program came from, e.g. corpus/batch
    fixes: list[str] = field(default_factory=list)  # harness fixes enabled for this run
    feedback: str = FULL  # how wrong output was reported in repairs
    attempts: int = 0
    kept_attempt: int = 0  # the attempt the result fields describe: the last, or under
    #                       "sample" the best
    passed: bool = False
    passed_first_try: bool = False
    final_stage: str = ""
    compile_ok: bool = False
    tests_passed: int = 0
    tests_total: int = 0
    cases_dropped: int = 0
    cases_generated: int = 0  # cases kept after dropping COBOL failures: the fixed denominator
    repeated_repairs: int = 0
    prompt_tokens: int = 0
    completion_tokens: int = 0
    llm_latency_s: float = 0.0
    wall_s: float = 0.0
    source_sha256: str = ""
    inputs_sha256: str = ""
    error: str = ""
    attempt_log: list[AttemptRecord] = field(default_factory=list)

    def to_json(self) -> dict[str, Any]:
        return asdict(self)


def _sha(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()[:16]


def _failure_summary(vr: VerifyResult) -> str:
    if vr.stage is Stage.NO_CODE:
        return "no Java code in answer"
    if vr.stage is Stage.STATIC:
        return f"floating point used ({len(vr.static_violations)} lines)"
    if vr.stage is Stage.COMPILE:
        first = vr.compile_errors.splitlines()[0] if vr.compile_errors else ""
        return f"compile error: {first[:160]}"
    bad = vr.first_failure()
    if bad is None:
        return ""
    return f"{bad.kind} on {vr.total - vr.passed}/{vr.total} cases (first: {bad.name})"


def feedback_for(
    vr: VerifyResult,
    fixes: tuple[str, ...] = (),
    feedback: str = FULL,
    baseline: Baseline | None = None,
    layouts: list[Layout] | None = None,
) -> str:
    """The repair prompt for a failed verification."""
    if vr.stage is Stage.NO_CODE:
        return prompts.repair_no_code()
    if vr.stage is Stage.STATIC:
        if FLOAT_HINTS in fixes:
            return prompts.repair_static_hints(vr.static_violations)
        return prompts.repair_static(vr.static_violations)
    if vr.stage is Stage.COMPILE:
        return prompts.repair_compile(vr.compile_errors)
    bad = vr.first_failure()
    assert bad is not None, "feedback requested for a passing translation"
    if feedback == FOCUSED and baseline is not None:
        return focused_feedback(vr, baseline, layouts or [])
    if bad.kind == "mismatch":
        return prompts.repair_mismatch(bad.shown, bad.detail, vr.passed, vr.total, bad.has_files)
    return prompts.repair_runtime(bad.shown, bad.detail, bad.has_files)


class _Artifacts:
    """Writes explanation, each attempt's Java and feedback to disk (optional)."""

    def __init__(self, root: Path | None) -> None:
        self.root = root
        if root:
            root.mkdir(parents=True, exist_ok=True)

    def write(self, name: str, text: str) -> None:
        if self.root:
            (self.root / name).write_text(text, encoding="utf-8")


def translate_program(
    path: Path,
    provider: LLMProvider,
    tc: Toolchain,
    cfg: PipelineConfig,
    *,
    run_id: str,
    log: Log = lambda _msg: None,
) -> RunRecord:
    """Translate one COBOL program, verifying and repairing up to ``cfg.max_attempts`` times."""
    start = time.monotonic()
    source = path.read_text(encoding="utf-8")
    program = path.stem.upper()
    # Copybooks are looked up next to the program and in its copybooks/ folder.
    expanded = expand_copybooks(source, [path.parent / "copybooks", path.parent])
    full = expanded.source if expanded.copybooks else source
    copybooks = [(c.name, c.text) for c in expanded.copybooks]
    p = cfg.params
    rec = RunRecord(
        run_id=run_id,
        timestamp=datetime.now(UTC).isoformat(timespec="seconds"),
        program=program,
        provider=provider.name,
        model=provider.model,
        temperature=p.temperature,
        seed=p.seed,
        num_ctx=p.num_ctx,
        max_attempts=cfg.max_attempts,
        input_seed=cfg.input_seed,
        repair_strategy=cfg.repair_strategy,
        repair_temperature=(
            cfg.repair_temperature if cfg.repair_strategy != "replay" else p.temperature
        ),
        prompt_variant=cfg.prompt_variant,
        fixes=sorted(cfg.fixes),
        feedback=cfg.feedback,
        source_sha256=_sha(full.encode()),
    )
    art = _Artifacts(cfg.artifacts_dir / program if cfg.artifacts_dir else None)

    io = program_io(full)
    cases = generate_cases(full, seed=cfg.input_seed, n_random=cfg.n_random, program=program, io=io)
    rec.inputs_sha256 = _sha(
        b"".join(c.stdin + b"".join(n.encode() + d for n, d in c.files) for c in cases)
    )
    outputs = tuple(spec.assign for spec in io.outputs)
    baseline = cobol_baseline(full, cases, tc, outputs)
    layouts = output_layouts(full) if cfg.feedback == FOCUSED else []
    rec.cases_dropped = len(baseline.dropped)
    rec.cases_generated = len(baseline.cases)
    log(f"{program}: {len(baseline.cases)} test cases ({len(baseline.dropped)} dropped)")

    def ask(messages: list[Message], params: GenerationParams = p) -> LLMResponse:
        try:
            resp = provider.chat(messages, params)
        except GenerationAborted as exc:
            # The model's output made the server give up: a failed answer, not a crash.
            log(f"{program}: generation aborted: {exc}")
            return LLMResponse("", 0, 0, 0.0, aborted=str(exc))
        rec.prompt_tokens += resp.prompt_tokens
        rec.completion_tokens += resp.completion_tokens
        rec.llm_latency_s += resp.latency_s
        return resp

    system = Message("system", prompts.SYSTEM)
    explanation = ask([system, Message("user", prompts.explain(source, copybooks))]).text
    art.write("explanation.md", explanation)
    log(f"{program}: explained ({len(explanation.split())} words)")

    request = Message(
        "user",
        prompts.translate(
            source,
            explanation,
            _describe_inputs(io),
            cfg.prompt_variant,
            copybooks,
            files=io.uses_files,
        ),
    )
    messages = [system, request]
    previous: str | None = None
    support = prompts.support_files(cfg.prompt_variant)
    for attempt in range(1, cfg.max_attempts + 1):
        params = cfg.attempt_params(attempt)
        resp = ask(messages, params)
        java = None if resp.aborted else prompts.extract_java(resp.text)
        vr = verify_java(java, baseline, tc, support, fixes=cfg.fixes)
        if vr.fixes_applied:
            # The model's own code is kept beside the fixed code that was verified.
            art.write(f"attempt-{attempt}.model.java", java or "")
            java = vr.java
        art.write(
            f"attempt-{attempt}.java",
            f"(generation aborted: {resp.aborted})\n" if resp.aborted else java or resp.text,
        )
        repeated = attempt > 1 and _same_code(java, previous)
        rec.repeated_repairs += repeated
        failure = f"generation aborted: {resp.aborted}" if resp.aborted else _failure_summary(vr)
        _record_attempt(rec, attempt, vr, resp, params, repeated, failure)
        log(f"{program}: attempt {attempt}: {vr.stage} {vr.passed}/{vr.total} {failure}".rstrip())
        if vr.stage is Stage.PASSED:
            rec.passed = True
            rec.passed_first_try = attempt == 1
            art.write("Main.java", java or "")
            break
        feedback = (
            prompts.repair_aborted(resp.aborted)
            if resp.aborted
            else feedback_for(vr, cfg.fixes, cfg.feedback, baseline, layouts)
        )
        art.write(f"attempt-{attempt}.feedback.txt", feedback)
        previous = java
        if cfg.repair_strategy == SAMPLE:
            messages = [system, request]  # the feedback is saved but never sent
        elif cfg.repair_strategy == "replay":
            messages = [system, request, Message("assistant", resp.text), Message("user", feedback)]
        else:
            repair = prompts.repair(request.content, java or resp.text, feedback)
            messages = [system, Message("user", repair)]

    if cfg.repair_strategy == SAMPLE:
        _keep_best(rec)
    rec.wall_s = round(time.monotonic() - start, 2)
    rec.llm_latency_s = round(rec.llm_latency_s, 2)
    return rec


_STAGE_ORDER = ["no_code", "static_check", "compile", "run", "passed"]


def _keep_best(rec: RunRecord) -> None:
    """Point the record's result fields at its best attempt: furthest stage, then most
    cases matched; the earliest attempt wins a tie."""
    best = max(
        rec.attempt_log,
        key=lambda a: (_STAGE_ORDER.index(a.stage), a.tests_passed, -a.attempt),
    )
    rec.kept_attempt = best.attempt
    rec.final_stage = best.stage
    rec.compile_ok = best.compile_ok
    rec.tests_passed = best.tests_passed
    rec.tests_total = best.tests_total


def _describe_inputs(io: ProgramIO) -> str:
    if io.uses_files:
        return prompts.describe_io(io)
    assert io.stdin_record is not None
    return prompts.describe_record(*io.stdin_record)


def _same_code(a: str | None, b: str | None) -> bool:
    """True if two answers contain the same program, ignoring whitespace."""
    if a is None or b is None:
        return False
    return "".join(a.split()) == "".join(b.split())


def _record_attempt(
    rec: RunRecord,
    attempt: int,
    vr: VerifyResult,
    resp: LLMResponse,
    params: GenerationParams,
    repeated: bool,
    failure: str,
) -> None:
    rec.attempts = attempt
    rec.kept_attempt = attempt
    rec.final_stage = str(vr.stage)
    rec.compile_ok = vr.compile_ok
    rec.tests_passed = vr.passed
    rec.tests_total = vr.total
    rec.attempt_log.append(
        AttemptRecord(
            attempt=attempt,
            stage=str(vr.stage),
            compile_ok=vr.compile_ok,
            tests_passed=vr.passed,
            tests_total=vr.total,
            failure=failure,
            repeated_code=repeated,
            temperature=params.temperature,
            seed=params.seed,
            prompt_tokens=resp.prompt_tokens,
            completion_tokens=resp.completion_tokens,
            llm_latency_s=round(resp.latency_s, 2),
            fixes_applied=vr.fixes_applied,
            stage_before_fixes=vr.stage_before_fixes,
            harness_reruns=vr.harness_reruns,
        )
    )


__all__ = [
    "REPAIR_STRATEGIES",
    "SAMPLE",
    "Baseline",
    "PipelineConfig",
    "RunRecord",
    "translate_program",
]
