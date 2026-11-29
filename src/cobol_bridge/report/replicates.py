"""Repeated runs of one configuration with different seeds: the noise band.

A change counts as an improvement only if it beats the spread between seeds
of the same baseline configuration. Runs are grouped by model, repair
strategy and prompt variant; within a group, only complete runs (every
program of the corpus) are used, and the latest run per seed.
"""

from __future__ import annotations

from collections import defaultdict
from collections.abc import Iterable
from dataclasses import dataclass
from pathlib import Path
from typing import Any

from cobol_bridge.report.render import RunSummary, generated_cases, summarise

Record = dict[str, Any]


@dataclass(frozen=True)
class Replicates:
    model: str
    config: str
    seeds: list[int]
    runs: list[RunSummary]  # one per seed, in seed order


def _key(r: Record) -> tuple[str, str, str]:
    return r["model"], str(r.get("repair_strategy", "replay")), str(r.get("prompt_variant", "base"))


def group_replicates(records: Iterable[Record], artifacts: Path | None = None) -> list[Replicates]:
    """Configurations that were run with at least two seeds."""
    records = list(records)
    programs = {r["program"] for r in records}
    by_run: dict[str, list[Record]] = defaultdict(list)
    for r in records:
        by_run[r["run_id"]].append(r)
    generated = generated_cases(records)
    groups: dict[tuple[str, str, str], dict[int, str]] = defaultdict(dict)
    for rid, recs in by_run.items():
        if {r["program"] for r in recs} != programs:
            continue  # an interrupted or partial run
        seed = int(recs[0]["seed"])
        latest = groups[_key(recs[0])].get(seed, "")
        groups[_key(recs[0])][seed] = max(rid, latest)
    out: list[Replicates] = []
    for _, seeds in sorted(groups.items()):
        if len(seeds) < 2:
            continue
        runs = [summarise(seeds[s], by_run[seeds[s]], artifacts, generated) for s in sorted(seeds)]
        out.append(Replicates(runs[0].model, runs[0].config, sorted(seeds), runs))
    return out


def _spread(values: list[int]) -> str:
    """'21, 25, 19 (range 19 to 25)'."""
    listed = ", ".join(str(v) for v in values)
    return f"{listed} (range {min(values)} to {max(values)})" if len(set(values)) > 1 else listed


def render_replicates(groups: list[Replicates], corpus: str = "corpus") -> str:
    if not groups:
        return ""
    lines = [
        f"## Repeated runs: {corpus}",
        "",
        "The same configuration run with different seeds. Only the sampling seed changes; "
        "programs and test inputs are identical. The first attempt runs at temperature 0, "
        "so most of the spread comes from the repair attempts.",
        "",
        "| Model, configuration | Seeds | Programs passing | Final attempt compiles "
        "| Test cases matched |",
        "|---|---|---|---|---|",
    ]
    for g in groups:
        denominator = g.runs[0].cases_generated
        of = f" of {denominator}" if denominator else ""
        lines.append(
            f"| `{g.model}`, {g.config} | {', '.join(map(str, g.seeds))} "
            f"| {_spread([r.passed for r in g.runs])} of {g.runs[0].programs} "
            f"| {_spread([r.compiled for r in g.runs])} "
            f"| {_spread([r.cases_passed for r in g.runs])}{of} |"
        )
    return "\n".join(lines) + "\n"


def _cell(records: list[Record], generated: int) -> str:
    """'pass 1/3 · 12 to 23 of 23': seeds passing, then the range of cases matched."""
    passes = sum(bool(r["passed"]) for r in records)
    matched = [int(r["tests_passed"]) for r in records]
    lo, hi = min(matched), max(matched)
    cases = f"{lo}" if lo == hi else f"{lo} to {hi}"
    return f"pass {passes}/{len(records)} · {cases} of {generated}"


def render_program_grid(groups: list[Replicates], corpus: str = "corpus") -> str:
    """One row per program, one column per configuration: passes across seeds and cases matched.

    For the probe corpus this is the feature x model grid.
    """
    if not groups:
        return ""
    programs = sorted({r["program"] for g in groups for run in g.runs for r in run.records})
    head = "| Program | " + " | ".join(f"`{g.model}`<br>{g.config}" for g in groups) + " |"
    lines = [
        f"## Per program across seeds: {corpus}",
        "",
        "Each cell: the seeds in which the program passed, then the range of test cases "
        "matched by the final attempt across seeds.",
        "",
        head,
        "|---|" + "---|" * len(groups),
    ]
    for program in programs:
        cells = []
        for g in groups:
            recs = [r for run in g.runs for r in run.records if r["program"] == program]
            total = max(int(r.get("cases_generated") or r["tests_total"]) for r in recs)
            cells.append(_cell(recs, total))
        lines.append(f"| `{program}` | " + " | ".join(cells) + " |")
    return "\n".join(lines) + "\n"
