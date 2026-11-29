"""Tag every error of every saved attempt, not just the first one.

``failures.py`` reads the feedback file, which holds only javac's first 40
lines or the diff of the first failing case. Here each saved
``attempt-N.java`` is compiled and run again against a freshly computed COBOL
baseline (the inputs are regenerated from the recorded seed and checked
against the recorded hash), and every problem gets a tag:

* each javac error, by its message;
* each floating-point line;
* each failing case's runtime exception or timeout;
* each differing output line pair, aligned with difflib, classified with the
  same rules as ``failures.py`` and traced to the COBOL field that printed the
  first wrong column (``inputs/layout.py``).

Re-verification is deterministic for everything but timeouts, so each
attempt also records whether it reached the same stage as when it was run.

From the tags of consecutive attempts, ``repair_outcomes`` says what each
repair did to the error it was told about: fixed, reduced, stayed, or
replaced by a failure at an earlier stage.
"""

from __future__ import annotations

import difflib
import hashlib
import itertools
import re
from collections import Counter
from collections.abc import Iterable
from dataclasses import asdict, dataclass, field
from pathlib import Path
from typing import Any

from cobol_bridge.inputs.generator import generate_cases
from cobol_bridge.inputs.layout import Layout, blame, first_column, output_layouts, pic_class
from cobol_bridge.inputs.programio import expand_copybooks, program_io
from cobol_bridge.llm import prompts
from cobol_bridge.pipeline.compare import normalize
from cobol_bridge.pipeline.verify import Baseline, VerifyResult, cobol_baseline, verify_java
from cobol_bridge.report import failures as f
from cobol_bridge.sandbox.toolchain import Toolchain

Record = dict[str, Any]

STAGES = ["no_code", "static_check", "compile", "run", "passed"]
_JAVAC_ERROR = re.compile(r"^\S+\.java:\d+: error:", re.MULTILINE)


@dataclass(frozen=True)
class Tag:
    category: str
    case: str = ""  # the test case, for runtime and output problems
    field: str = ""  # the COBOL item that printed the first wrong column
    pic: str = ""
    kind: str = ""  # pic_class of that item, or "untraced"


@dataclass
class AttemptDiagnosis:
    run_id: str
    model: str
    variant: str
    corpus: str
    seed: int
    program: str
    attempt: int
    recorded_stage: str
    stage: str
    cases_passed: int
    cases_total: int
    repeated_code: bool
    feedback_category: str  # the first-symptom category the repair prompt was built from
    tags: list[Tag] = field(default_factory=list)

    @property
    def key(self) -> tuple[str, str, int]:
        return self.run_id, self.program, self.attempt

    def to_json(self) -> dict[str, Any]:
        return asdict(self)

    @classmethod
    def from_json(cls, data: dict[str, Any]) -> AttemptDiagnosis:
        tags = [Tag(**t) for t in data.pop("tags")]
        return cls(**data, tags=tags)


# --------------------------------------------------------------------------- tagging


def compile_tags(errors: str) -> list[Tag]:
    """One tag per javac error, classified by its own message block."""
    starts = [m.start() for m in _JAVAC_ERROR.finditer(errors)]
    if not starts:
        return [Tag(f.classify_compile(errors))] if errors.strip() else []
    blocks = [errors[a:b] for a, b in zip(starts, [*starts[1:], len(errors)], strict=True)]
    return [Tag(f.classify_compile(b)) for b in blocks]


def _traced(category: str, case: str, expected: str, actual: str, layouts: list[Layout]) -> Tag:
    seg = blame(layouts, expected, first_column(expected, actual))
    if seg is None:
        return Tag(category, case, kind="untraced")
    return Tag(category, case, seg.name, seg.pic or "", pic_class(seg))


def mismatch_tags(case: str, expected: bytes, actual: bytes, layouts: list[Layout]) -> list[Tag]:
    """One tag per differing line: paired lines are classified, unpaired ones are lines missing."""
    exp, act = normalize(expected), normalize(actual)
    tags: list[Tag] = []
    matcher = difflib.SequenceMatcher(a=exp, b=act, autojunk=False)
    for op, i1, i2, j1, j2 in matcher.get_opcodes():
        if op == "equal":
            continue
        pairs = list(zip(exp[i1:i2], act[j1:j2], strict=False))
        for e, a in pairs:
            tags.append(_traced(f.classify_lines(e, a), case, e, a, layouts))
        tags.extend(Tag(f.M_LINES, case, kind="line missing") for _ in exp[i1 + len(pairs) : i2])
        tags.extend(Tag(f.M_LINES, case, kind="line extra") for _ in act[j1 + len(pairs) : j2])
    return tags


def verify_tags(vr: VerifyResult, baseline: Baseline, layouts: list[Layout]) -> list[Tag]:
    if vr.static_violations:
        return [Tag(f.FLOAT) for _ in vr.static_violations]
    if vr.compile_errors:
        return compile_tags(vr.compile_errors)
    tags: list[Tag] = []
    for c in vr.cases:
        if c.kind == "mismatch":
            tags.extend(mismatch_tags(c.name, baseline.outputs[c.name], c.actual, layouts))
        elif c.kind == "runtime_error":
            tags.append(Tag(f.classify_runtime(c.detail), c.name))
        elif c.kind == "timeout":
            tags.append(Tag(f.R_TIMEOUT, c.name))
    return tags


# --------------------------------------------------------------------------- re-running


class InputsChanged(RuntimeError):
    """The regenerated test inputs do not hash to what the run recorded."""


def _sha(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()[:16]


@dataclass(frozen=True)
class Program:
    baseline: Baseline
    layouts: list[Layout]


def load_program(root: Path, record: Record, tc: Toolchain, n_random: int = 20) -> Program:
    """The COBOL baseline for a recorded run, rebuilt from the corpus and the run's seeds."""
    corpus = root / record.get("corpus", "corpus")
    path = corpus / f"{record['program']}.cbl"
    expanded = expand_copybooks(path.read_text(encoding="utf-8"), [corpus / "copybooks", corpus])
    source = expanded.source if expanded.copybooks else path.read_text(encoding="utf-8")
    io = program_io(source)
    cases = generate_cases(
        source, seed=record["input_seed"], n_random=n_random, program=record["program"], io=io
    )
    digest = _sha(b"".join(c.stdin + b"".join(n.encode() + d for n, d in c.files) for c in cases))
    if record.get("inputs_sha256") and digest != record["inputs_sha256"]:
        raise InputsChanged(f"{record['program']}: inputs {digest} != {record['inputs_sha256']}")
    baseline = cobol_baseline(source, cases, tc, tuple(s.assign for s in io.outputs))
    return Program(baseline, output_layouts(source))


def diagnose_record(
    record: Record, program: Program, artifacts: Path, tc: Toolchain
) -> list[AttemptDiagnosis]:
    """Re-verify every saved attempt of one recorded translation and tag its errors."""
    out: list[AttemptDiagnosis] = []
    folder = artifacts / record["run_id"] / record["program"]
    support = prompts.support_files(record.get("prompt_variant") or "base")
    for a in record["attempt_log"]:
        n = a["attempt"]
        text = (folder / f"attempt-{n}.java").read_text(encoding="utf-8")
        fb = folder / f"attempt-{n}.feedback.txt"
        feedback = fb.read_text(encoding="utf-8") if fb.exists() else ""
        if a["failure"].startswith("generation aborted"):
            stage, passed, total, tags = a["stage"], 0, 0, [Tag(f.ABORTED)]
        elif a["stage"] == "no_code":
            stage, passed, total, tags = "no_code", 0, 0, [Tag(f.NO_CODE)]
        else:
            # The saved code is what was verified, after any harness fixes; re-run
            # it with the same fixes so the stage matches the record.
            fixes = tuple(record.get("fixes") or ())
            vr = verify_java(
                text, program.baseline, tc, support, max_error_lines=100_000, fixes=fixes
            )
            stage, passed, total = str(vr.stage), vr.passed, vr.total
            tags = verify_tags(vr, program.baseline, program.layouts)
        out.append(
            AttemptDiagnosis(
                run_id=record["run_id"],
                model=record["model"],
                variant=record.get("prompt_variant") or "base",
                corpus=record.get("corpus", "corpus"),
                seed=record["seed"],
                program=record["program"],
                attempt=n,
                recorded_stage=a["stage"],
                stage=stage,
                cases_passed=passed,
                cases_total=total,
                repeated_code=a["repeated_code"],
                feedback_category=(
                    f.classify(a["stage"], a["failure"], feedback) if a["stage"] != "passed" else ""
                ),
                tags=tags,
            )
        )
    return out


# --------------------------------------------------------------------------- summaries


def bucket(category: str) -> str:
    return f.R_EXCEPTION if category.startswith(f.R_EXCEPTION) else category


@dataclass(frozen=True)
class RepairOutcome:
    model: str
    program: str
    attempt: int  # the repaired attempt (2, 3, ...)
    target: str  # the category the repair prompt showed
    outcome: str


FIXED = "target gone"
REDUCED = "target reduced"
STAYED = "target stayed"
IDENTICAL = "identical code returned"
EARLIER = "failed at an earlier stage"
OUTCOMES = [FIXED, REDUCED, STAYED, IDENTICAL, EARLIER]


def _outcome(before: AttemptDiagnosis, after: AttemptDiagnosis) -> str:
    if after.repeated_code:
        return IDENTICAL
    if STAGES.index(after.stage) < STAGES.index(before.stage):
        return EARLIER
    target = bucket(before.feedback_category)
    n_before = sum(bucket(t.category) == target for t in before.tags)
    n_after = sum(bucket(t.category) == target for t in after.tags)
    if after.stage == "passed" or n_after == 0:
        return FIXED
    return REDUCED if n_after < n_before else STAYED


def repair_outcomes(diagnoses: Iterable[AttemptDiagnosis]) -> list[RepairOutcome]:
    """What each repair did to the error category its prompt was built from."""
    by_translation: dict[tuple[str, str], list[AttemptDiagnosis]] = {}
    for d in diagnoses:
        by_translation.setdefault((d.run_id, d.program), []).append(d)
    out: list[RepairOutcome] = []
    for attempts in by_translation.values():
        attempts.sort(key=lambda d: d.attempt)
        for before, after in itertools.pairwise(attempts):
            out.append(
                RepairOutcome(
                    after.model,
                    after.program,
                    after.attempt,
                    bucket(before.feedback_category),
                    _outcome(before, after),
                )
            )
    return out


def category_counts(diagnoses: Iterable[AttemptDiagnosis]) -> tuple[Counter[str], Counter[str]]:
    """(attempts showing each category, total occurrences of each category)."""
    attempts: Counter[str] = Counter()
    occurrences: Counter[str] = Counter()
    for d in diagnoses:
        cats = [bucket(t.category) for t in d.tags]
        occurrences.update(cats)
        attempts.update(set(cats))
    return attempts, occurrences


def field_kinds(diagnoses: Iterable[AttemptDiagnosis]) -> Counter[str]:
    """Wrong output lines by the kind of COBOL item that printed the first wrong column."""
    return Counter(t.kind for d in diagnoses for t in d.tags if t.category.startswith("output"))


def _md(header: list[str], rows: list[list[str]]) -> str:
    lines = ["| " + " | ".join(header) + " |", "|" + "---|" * len(header)]
    lines += ["| " + " | ".join(r) + " |" for r in rows]
    return "\n".join(lines)


def render(diagnoses: list[AttemptDiagnosis], title: str) -> str:
    """Markdown: categories, traced field kinds and repair outcomes, one column per model."""
    models = sorted({d.model for d in diagnoses})
    per = {m: [d for d in diagnoses if d.model == m] for m in models}
    failed = {m: [d for d in per[m] if d.stage != "passed"] for m in models}
    counts = {m: category_counts(failed[m]) for m in models}
    head = ["", *[f"`{m}`" for m in models]]

    order = [c for c in f.ORDER if any(counts[m][0][c] for m in models)]
    cat_rows = [
        [c, *[f"{counts[m][0][c]} ({counts[m][1][c]})" if counts[m][0][c] else "" for m in models]]
        for c in order
    ]
    cat_rows.append(["**failed attempts**", *[str(len(failed[m])) for m in models]])

    kinds = {m: field_kinds(failed[m]) for m in models}
    kind_names = sorted(
        {k for m in models for k in kinds[m]}, key=lambda k: -sum(kinds[m][k] for m in models)
    )
    kind_rows = [[k, *[str(kinds[m][k] or "") for m in models]] for k in kind_names]

    rep = {m: Counter(o.outcome for o in repair_outcomes(per[m])) for m in models}
    rep_rows = [[o, *[str(rep[m][o] or "") for m in models]] for o in OUTCOMES]
    rep_rows.append(["**repairs**", *[str(sum(rep[m].values())) for m in models]])

    drift = sum(d.stage != d.recorded_stage for d in diagnoses)
    return (
        "\n\n".join(
            [
                f"# {title}",
                f"{len(diagnoses)} attempts re-run; {drift} reached a different stage than when "
                "recorded (timeouts are the only expected source).",
                "## Every error, by category",
                "Failed attempts showing each category, with total occurrences in brackets "
                "(javac errors, floating-point lines, failing cases or differing output lines).",
                _md(head, cat_rows),
                "## Wrong output lines, by the COBOL item that printed them",
                "The kind of item covering the first wrong column of each differing line, "
                "traced from the DISPLAY or WRITE layout.",
                _md(head, kind_rows),
                "## What each repair did to the error it was shown",
                _md(head, rep_rows),
            ]
        )
        + "\n"
    )
