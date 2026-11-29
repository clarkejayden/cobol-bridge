"""Seed replicates: one row per configuration, the spread across seeds."""

from __future__ import annotations

from typing import Any

from cobol_bridge.report.replicates import (
    group_replicates,
    render_program_grid,
    render_replicates,
)


def rec_with_seed(run_id: str, seed: int, program: str, **kw: Any) -> dict[str, Any]:
    base: dict[str, Any] = {
        "run_id": run_id,
        "model": "m",
        "program": program,
        "seed": seed,
        "repair_strategy": "fresh",
        "prompt_variant": "base",
        "repeated_repairs": 0,
        "passed": False,
        "passed_first_try": False,
        "compile_ok": True,
        "final_stage": "run",
        "tests_passed": 0,
        "tests_total": 0,
        "attempts": 3,
        "llm_latency_s": 30.0,
        "prompt_tokens": 100,
        "completion_tokens": 50,
        "attempt_log": [{"stage": "run"}] * 3,
    }
    base.update(kw)
    return base


def runs(
    seed: int, run_id: str, passed: tuple[int, ...], programs: tuple[str, ...] = ("P1", "P2")
) -> list[Any]:
    return [
        rec_with_seed(run_id, seed, p, tests_passed=k, tests_total=10, cases_generated=10)
        for p, k in zip(programs, passed, strict=False)
    ]


def test_spread_across_seeds() -> None:
    records = [
        *runs(42, "r1", (3, 4)),
        *runs(43, "r2", (5, 0)),
        *runs(44, "r3", (2, 2)),
        *runs(44, "r0", (9, 9)),  # an older run of seed 44: the latest one counts
        *runs(45, "r9", (1,), programs=("P1",)),  # incomplete: left out
    ]
    groups = group_replicates(records)
    assert len(groups) == 1
    g = groups[0]
    assert g.seeds == [42, 43, 44]
    assert [r.cases_passed for r in g.runs] == [7, 5, 4]
    table = render_replicates(groups)
    assert "| 7, 5, 4 (range 4 to 7) of 20 |" in table
    assert "| 0, 0, 0 of 2 |" in table


def test_single_seed_is_not_a_replicate() -> None:
    assert group_replicates(runs(42, "r1", (1, 1))) == []
    assert render_replicates([]) == ""


def test_program_grid() -> None:
    records = [*runs(42, "r1", (3, 10)), *runs(43, "r2", (5, 10))]
    records[1]["passed"] = True
    grid = render_program_grid(group_replicates(records))
    assert "| `P1` | pass 0/2 · 3 to 5 of 10 |" in grid
    assert "| `P2` | pass 1/2 · 10 of 10 |" in grid


def test_harness_fixes_are_their_own_configuration() -> None:
    fixed = [
        {**r, "fixes": ["prose", "imports"]}
        for r in [*runs(42, "f1", (8, 8)), *runs(43, "f2", (9, 9))]
    ]
    records = [*runs(42, "r1", (3, 4)), *runs(43, "r2", (5, 0)), *fixed]
    groups = group_replicates(records)
    assert [(g.config, [r.cases_passed for r in g.runs]) for g in groups] == [
        ("fresh repair", [7, 5]),
        ("fresh repair, fixes: imports, prose", [16, 18]),
    ]
