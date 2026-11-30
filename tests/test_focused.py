"""Focused repair feedback: one problem, its line, columns and COBOL field (plan step 3)."""

from __future__ import annotations

from pathlib import Path

import pytest

from cobol_bridge.inputs.layout import output_layouts
from cobol_bridge.llm.fake import FakeProvider
from cobol_bridge.pipeline.focused import focused_feedback, most_common
from cobol_bridge.pipeline.loop import PipelineConfig, translate_program
from cobol_bridge.pipeline.verify import Baseline, CaseResult, Stage, VerifyResult
from cobol_bridge.report import failures as f
from cobol_bridge.report.failures import classify_mismatch
from cobol_bridge.report.render import config_key
from cobol_bridge.sandbox.toolchain import Toolchain

ROOT = Path(__file__).resolve().parents[1]
PROGRAM = ROOT / "corpus" / "SALESTAX.cbl"
SOURCE = PROGRAM.read_text()
CORRECT = (ROOT / "tests" / "fixtures" / "salestax_correct.java").read_text()

# TOTAL one character too narrow (every valid record), and "(EXEMPT)" misspelt (exempt ones only).
NARROW = CORRECT.replace("edit(total, 12)", "edit(total, 11)")
BOTH = NARROW.replace('" (EXEMPT)"', '" (EXEMPTED)"')


def case(name: str, expected: str, actual: str) -> tuple[CaseResult, bytes]:
    passed = expected == actual
    kind = "pass" if passed else "mismatch"
    return CaseResult(name, b"", passed, kind, shown=f"<{name}>", actual=actual.encode()), (
        expected.encode()
    )


def result(*cases: tuple[CaseResult, bytes]) -> tuple[VerifyResult, Baseline]:
    vr = VerifyResult(Stage.RUN, cases=[c for c, _ in cases])
    baseline = Baseline([], {c.name: e for c, e in cases}, [])
    return vr, baseline


LINES = "STATE    CA  RATE  7.25%\nSUBTOTAL     100.00\nTAX            7.25\n"


def test_the_problem_in_most_cases_is_chosen_and_traced_to_its_field() -> None:
    good = LINES + "TOTAL        107.25\n"
    vr, baseline = result(
        case("zeros", good, good),
        case("a", good, LINES + "TOTAL       107.25\n"),
        case("b", good, LINES + "TOTAL       107.25\n"),
        case("c", good, good.replace("STATE    CA", "STATE    NY")),
    )
    problem, n = most_common(vr, baseline, output_layouts(SOURCE))
    assert (problem.category, n, problem.line) == (f.M_SPACING, 2, 4)
    assert problem.segment is not None and problem.segment.name == "OUT-TOTAL"
    assert problem.segment.pic == "Z,ZZZ,ZZ9.99"


def test_focused_feedback_names_line_columns_field_and_passing_cases() -> None:
    good = LINES + "TOTAL        107.25\n"
    vr, baseline = result(
        case("zeros", good, good),
        case("a", good, LINES + "TOTAL       107.25\n"),
    )
    text = focused_feedback(vr, baseline, output_layouts(SOURCE))
    assert "matches COBOL on 1 of 2 test inputs" in text
    assert "It appears in 1 of the 1 failing inputs" in text
    assert "Output line 4" in text
    assert "columns 8-19 of this line from OUT-TOTAL PIC Z,ZZZ,ZZ9.99 (12 characters)" in text
    assert "already match COBOL exactly: zeros" in text
    # The line pair is a diff block, so the failure report classifies it like full feedback.
    assert classify_mismatch(text) == f.M_SPACING


def test_a_missing_line_is_reported_as_one() -> None:
    good = LINES + "TOTAL        107.25\n"
    vr, baseline = result(case("a", good, LINES))
    text = focused_feedback(vr, baseline, output_layouts(SOURCE))
    assert "COBOL prints this line and your program leaves it out" in text
    assert "-TOTAL        107.25" in text and "already match" not in text


def test_runtime_errors_count_as_a_problem() -> None:
    crash = CaseResult(
        "a",
        b"",
        False,
        "runtime_error",
        'exit code 1\nException in thread "main" java.lang.NumberFormatException: x',
        shown="<a>",
    )
    vr = VerifyResult(Stage.RUN, cases=[crash])
    text = focused_feedback(vr, Baseline([], {}, []), [])
    assert "the program crashes" in text and "NumberFormatException" in text


def test_feedback_style_is_part_of_the_configuration() -> None:
    base = {"model": "m", "repair_strategy": "fresh", "prompt_variant": "base", "fixes": []}
    assert config_key(base) != config_key({**base, "feedback": "focused"})
    assert config_key(base) == config_key({**base, "feedback": "full"})


def answer(code: str) -> str:
    return f"```java\n{code}```\n"


@pytest.mark.toolchain
def test_focused_feedback_reaches_the_repair_prompt(toolchain: Toolchain, tmp_path: Path) -> None:
    provider = FakeProvider(["It computes sales tax.", answer(BOTH), answer(CORRECT)])
    cfg = PipelineConfig(artifacts_dir=tmp_path, feedback="focused")
    rec = translate_program(PROGRAM, provider, toolchain, cfg, run_id="test")
    assert rec.passed and rec.feedback == "focused"
    assert "Fix this one problem first" in provider.calls[2][-1].content
    feedback = (tmp_path / "SALESTAX" / "attempt-1.feedback.txt").read_text()
    assert "OUT-TOTAL PIC Z,ZZZ,ZZ9.99" in feedback  # the narrow TOTAL fails more cases
    assert "EXEMPTED" not in feedback


@pytest.mark.toolchain
def test_full_feedback_is_unchanged(toolchain: Toolchain, tmp_path: Path) -> None:
    provider = FakeProvider(["It computes sales tax.", answer(NARROW), answer(CORRECT)])
    cfg = PipelineConfig(artifacts_dir=tmp_path)
    rec = translate_program(PROGRAM, provider, toolchain, cfg, run_id="test")
    assert rec.passed and rec.feedback == "full"
    prompt = provider.calls[2][-1].content
    assert "the difference is" in prompt and "Fix this one problem first" not in prompt
