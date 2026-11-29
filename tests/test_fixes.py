"""Deterministic harness fixes: missing imports, prose around the code, float hints."""

from __future__ import annotations

from pathlib import Path

import pytest

from cobol_bridge.llm.fake import FakeProvider
from cobol_bridge.llm.prompts import repair_static_hints
from cobol_bridge.pipeline.checks import floating_point_violations
from cobol_bridge.pipeline.fixes import (
    add_imports,
    fix_imports,
    fix_prose,
    float_hint,
    missing_imports,
    strip_prose,
)
from cobol_bridge.pipeline.loop import PipelineConfig, translate_program
from cobol_bridge.sandbox.toolchain import Toolchain

ROOT = Path(__file__).resolve().parents[1]
PROGRAM = ROOT / "corpus" / "SALESTAX.cbl"
CORRECT = (ROOT / "tests" / "fixtures" / "salestax_correct.java").read_text()

JAVAC = """Main.java:5: error: cannot find symbol
    BigDecimal x = BigDecimal.ZERO;
    ^
  symbol:   class BigDecimal
  location: class Main
Main.java:9: error: cannot find symbol
        x = x.setScale(2, RoundingMode.HALF_UP);
                          ^
  symbol:   variable RoundingMode
  location: class Main
Main.java:12: error: cannot find symbol
        total = totl;
                ^
  symbol:   variable totl
  location: class Main
3 errors
"""


def test_missing_imports_are_known_jdk_classes_only() -> None:
    assert missing_imports("public class Main {}", JAVAC) == [
        "java.math.BigDecimal",
        "java.math.RoundingMode",
    ]


def test_existing_imports_are_not_repeated() -> None:
    assert missing_imports("import java.math.*;\nclass Main {}", JAVAC) == []
    java = "import java.math.BigDecimal;\nclass Main {}"
    assert missing_imports(java, JAVAC) == ["java.math.RoundingMode"]


def test_imports_go_after_package_and_existing_imports() -> None:
    java = "package p;\nimport java.util.List;\n\npublic class Main {}\n"
    assert add_imports(java, ["java.math.BigDecimal"]) == (
        "package p;\nimport java.util.List;\nimport java.math.BigDecimal;\n\npublic class Main {}\n"
    )
    assert add_imports("class Main {}", ["java.io.File"]) == "import java.io.File;\nclass Main {}"


def test_fix_imports_notes_what_it_added() -> None:
    _, note = fix_imports("class Main {}", JAVAC)
    assert note == "imports: java.math.BigDecimal, java.math.RoundingMode"
    assert fix_imports("class Main {}", "Main.java:1: error: ';' expected") == (
        "class Main {}",
        None,
    )


def test_prose_around_the_program_is_removed() -> None:
    answer = (
        "The issue is the 2.5 rate. Here's the corrected program:\n\n"
        "import java.math.BigDecimal;\n\npublic class Main {\n  int x;\n}\n\n"
        "This now pads the field."
    )
    assert (
        strip_prose(answer) == "import java.math.BigDecimal;\n\npublic class Main {\n  int x;\n}\n"
    )
    fixed, note = fix_prose(answer)
    assert note == "prose: removed 4 lines outside the program"
    assert not floating_point_violations(fixed)  # the 2.5 was in the prose


def test_clean_code_is_left_alone() -> None:
    assert fix_prose(CORRECT) == (CORRECT, None)


@pytest.mark.parametrize(
    ("line", "hint"),
    [
        ("line 3: floating-point type: double rate = 0.05;", "declare it as BigDecimal"),
        ("line 3: floating-point type: double rate = 0.05;", 'new BigDecimal("0.05")'),
        ("line 7: floating-point literal: x = y.multiply(1.5);", 'new BigDecimal("1.5")'),
        ("line 9: Math function returning double: Math.round(a)", "setScale(0"),
        ("line 4: conversion to floating point: a.doubleValue()", "keep the value as BigDecimal"),
    ],
)
def test_float_hints(line: str, hint: str) -> None:
    assert hint in float_hint(line)


def test_float_hint_feedback_lists_each_line_with_its_fix() -> None:
    text = repair_static_hints(["line 3: floating-point literal: x = 0.5;"])
    assert (
        "- line 3: floating-point literal: x = 0.5;\n"
        '  fix: write the constant as new BigDecimal("0.5")' in text
    )


def answer(code: str) -> str:
    return f"```java\n{code}```\n"


@pytest.mark.toolchain
def test_import_fix_turns_a_compile_error_into_a_pass(toolchain: Toolchain, tmp_path: Path) -> None:
    no_import = CORRECT.replace("import java.math.BigDecimal;\n", "")
    provider = FakeProvider(["It computes sales tax.", answer(no_import)])
    cfg = PipelineConfig(artifacts_dir=tmp_path, fixes=("imports",))
    rec = translate_program(PROGRAM, provider, toolchain, cfg, run_id="test")
    assert rec.passed and rec.fixes == ["imports"]
    first = rec.attempt_log[0]
    assert first.fixes_applied == ["imports: java.math.BigDecimal"]
    assert first.stage_before_fixes == "compile"
    folder = tmp_path / "SALESTAX"
    assert "import java.math.BigDecimal;" in (folder / "attempt-1.java").read_text()
    assert "import java.math.BigDecimal;" not in (folder / "attempt-1.model.java").read_text()


@pytest.mark.toolchain
def test_without_the_fix_the_same_answer_fails(toolchain: Toolchain, tmp_path: Path) -> None:
    no_import = CORRECT.replace("import java.math.BigDecimal;\n", "")
    provider = FakeProvider(["It computes sales tax.", answer(no_import)])
    cfg = PipelineConfig(artifacts_dir=tmp_path, max_attempts=1)
    rec = translate_program(PROGRAM, provider, toolchain, cfg, run_id="test")
    assert rec.final_stage == "compile" and rec.attempt_log[0].fixes_applied == []


@pytest.mark.toolchain
def test_prose_fix_runs_before_the_floating_point_check(
    toolchain: Toolchain, tmp_path: Path
) -> None:
    # No code fence, and a decimal number in the prose: unfixed, the static check rejects it.
    unfenced = f"The rate is 7.25 percent.\n\n{CORRECT}\nThat matches the COBOL."
    provider = FakeProvider(["It computes sales tax.", unfenced])
    cfg = PipelineConfig(artifacts_dir=tmp_path, fixes=("prose",))
    rec = translate_program(PROGRAM, provider, toolchain, cfg, run_id="test")
    assert rec.passed
    assert rec.attempt_log[0].stage_before_fixes == "static_check"


@pytest.mark.toolchain
def test_float_hints_reach_the_repair_prompt(toolchain: Toolchain, tmp_path: Path) -> None:
    floaty = CORRECT.replace('new BigDecimal("7.25")', "BigDecimal.valueOf(7.25)")
    provider = FakeProvider(["It computes sales tax.", answer(floaty), answer(CORRECT)])
    cfg = PipelineConfig(artifacts_dir=tmp_path, fixes=("float-hints",))
    rec = translate_program(PROGRAM, provider, toolchain, cfg, run_id="test")
    assert [a.stage for a in rec.attempt_log] == ["static_check", "passed"]
    assert 'fix: write the constant as new BigDecimal("7.25")' in provider.calls[2][-1].content
    assert rec.attempt_log[0].fixes_applied == []  # feedback only, the code is not rewritten
