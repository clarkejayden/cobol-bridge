"""What the harness fixes would have done to attempts already recorded without them.

Each saved attempt that stopped at the floating-point check or at javac is
verified again with the code fixes enabled. This is exact for the code the
model wrote, but it is not a substitute for a run with the fixes: in a real
run a fixed attempt changes what the following repairs are shown.
"""

from __future__ import annotations

from collections import Counter, defaultdict
from dataclasses import dataclass
from pathlib import Path
from typing import Any

from cobol_bridge.llm import prompts
from cobol_bridge.pipeline.verify import verify_java
from cobol_bridge.report.diagnose import Program
from cobol_bridge.sandbox.toolchain import Toolchain

Record = dict[str, Any]
STAGES = ("no_code", "static_check", "compile", "run", "passed")


@dataclass(frozen=True)
class FixOutcome:
    run_id: str
    model: str
    program: str
    attempt: int
    final: bool  # the translation's last attempt
    before: str  # stage recorded without fixes
    after: str  # stage with the fixes
    cases_before: int
    cases_after: int
    applied: list[str]


def check_record(
    record: Record, program: Program, artifacts: Path, tc: Toolchain, fixes: tuple[str, ...]
) -> list[FixOutcome]:
    """Re-verify the attempts of one translation that failed before running, with ``fixes``."""
    folder = artifacts / record["run_id"] / record["program"]
    support = prompts.support_files(record.get("prompt_variant") or "base")
    last = record["attempt_log"][-1]["attempt"]
    out: list[FixOutcome] = []
    for a in record["attempt_log"]:
        if a["stage"] not in ("static_check", "compile"):
            continue
        text = (folder / f"attempt-{a['attempt']}.java").read_text(encoding="utf-8")
        vr = verify_java(text, program.baseline, tc, support, fixes=fixes)
        if not vr.fixes_applied:
            continue
        out.append(
            FixOutcome(
                run_id=record["run_id"],
                model=record["model"],
                program=record["program"],
                attempt=a["attempt"],
                final=a["attempt"] == last,
                before=a["stage"],
                after=str(vr.stage),
                cases_before=int(a["tests_passed"]),
                cases_after=vr.passed,
                applied=vr.fixes_applied,
            )
        )
    return out


def render(outcomes: list[FixOutcome], records: list[Record], title: str) -> str:
    """Per model: attempts the fixes changed, where they now stop, cases gained."""
    models = sorted({r["model"] for r in records})
    attempts = Counter(r["model"] for r in records for _ in r["attempt_log"])
    before_run = Counter(
        r["model"]
        for r in records
        for a in r["attempt_log"]
        if a["stage"] in ("static_check", "compile")
    )
    by_model: dict[str, list[FixOutcome]] = defaultdict(list)
    for o in outcomes:
        by_model[o.model].append(o)

    def row(label: str, cell: Any) -> str:
        return f"| {label} | " + " | ".join(str(cell(m)) for m in models) + " |"

    def moved(m: str, after: str) -> int:
        return sum(o.after == after for o in by_model[m])

    lines = [
        f"# {title}",
        "",
        "Saved attempts that stopped at the floating-point check or at javac, verified again "
        "with the fixes. Exact for the code the model wrote; a real run would differ after "
        "the first fixed attempt, because later repairs see different feedback.",
        "",
        "| | " + " | ".join(f"`{m}`" for m in models) + " |",
        "|---|" + "---|" * len(models),
        row("Attempts", lambda m: attempts[m]),
        row("Stopped before running", lambda m: before_run[m]),
        row("Changed by a fix", lambda m: len(by_model[m])),
        row("... now compile and run", lambda m: moved(m, "run") + moved(m, "passed")),
        row("... now pass", lambda m: moved(m, "passed")),
        row("... still fail to compile", lambda m: moved(m, "compile")),
        row(
            "Cases matched by changed attempts",
            lambda m: sum(o.cases_after for o in by_model[m]),
        ),
        "",
        "## Final attempts only",
        "",
        "Each translation is scored by its last attempt. If only the last attempt's code had "
        "been fixed:",
        "",
        "| | " + " | ".join(f"`{m}`" for m in models) + " |",
        "|---|" + "---|" * len(models),
        row("Translations", lambda m: sum(r["model"] == m for r in records)),
        row(
            "Final attempt compiles, recorded",
            lambda m: sum(bool(r["compile_ok"]) for r in records if r["model"] == m),
        ),
        row(
            "Final attempt compiles, with fixes",
            lambda m: (
                sum(bool(r["compile_ok"]) for r in records if r["model"] == m)
                + sum(o.final and o.after in ("run", "passed") for o in by_model[m])
            ),
        ),
        row(
            "Cases matched, recorded",
            lambda m: sum(int(r["tests_passed"]) for r in records if r["model"] == m),
        ),
        row(
            "Cases matched, with fixes",
            lambda m: (
                sum(int(r["tests_passed"]) for r in records if r["model"] == m)
                + sum(o.cases_after - o.cases_before for o in by_model[m] if o.final)
            ),
        ),
    ]
    fixes_used = Counter(note.split(":")[0] for o in outcomes for note in o.applied)
    if fixes_used:
        lines += [
            "",
            "Fixes that fired: " + ", ".join(f"{k} {v}" for k, v in sorted(fixes_used.items())),
        ]
    return "\n".join(lines) + "\n"
