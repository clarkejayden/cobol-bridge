"""Tagging every error of an attempt, and what each repair did."""

from __future__ import annotations

from cobol_bridge.inputs.layout import output_layouts
from cobol_bridge.report import failures as f
from cobol_bridge.report.diagnose import (
    EARLIER,
    FIXED,
    IDENTICAL,
    REDUCED,
    STAYED,
    AttemptDiagnosis,
    Tag,
    category_counts,
    compile_tags,
    mismatch_tags,
    repair_outcomes,
)

PROGRAM = "".join(
    f"       {line}\n"
    for line in [
        "IDENTIFICATION DIVISION.",
        "PROGRAM-ID. T.",
        "DATA DIVISION.",
        "WORKING-STORAGE SECTION.",
        "01  WS-NAME             PIC X(6).",
        "01  WS-N                PIC 9(2).",
        "01  WS-AMT              PIC -Z,ZZ9.99.",
        "PROCEDURE DIVISION.",
        "    DISPLAY 'NAME [' WS-NAME '] N ' WS-N",
        "    DISPLAY 'AMT' SPACE WS-AMT",
        "    DISPLAY 'END'",
        "    STOP RUN.",
    ]
)

JAVAC = """Main.java:3: error: cannot find symbol
    BigDecimal x = BigDecimal.ZERO;
    ^
  symbol:   class BigDecimal
  location: class Main
Main.java:9: error: incompatible types: int cannot be converted to boolean
        if (!count) {
             ^
Main.java:12: error: cannot find symbol
        total = totl;
                ^
  symbol:   variable totl
  location: class Main
3 errors
"""


def test_every_javac_error_is_tagged() -> None:
    assert [t.category for t in compile_tags(JAVAC)] == [f.C_IMPORT, f.C_TYPE, f.C_UNDECLARED]


def test_every_differing_line_is_tagged_and_traced() -> None:
    expected = b"NAME [AB    ] N 07\nAMT   -12.50\nEND\n"
    actual = b"NAME [AB] N 07\nAMT -12.50\n"
    tags = mismatch_tags("case-1", expected, actual, output_layouts(PROGRAM))
    assert [(t.category, t.field, t.kind) for t in tags] == [
        (f.M_SPACING, "WS-NAME", "alphanumeric"),
        (f.M_SPACING, "WS-AMT", "edited, with sign"),
        (f.M_LINES, "", "line missing"),
    ]
    assert {t.case for t in tags} == {"case-1"}


def diag(
    attempt: int, stage: str, cats: list[str], feedback: str = "", repeated: bool = False
) -> AttemptDiagnosis:
    return AttemptDiagnosis(
        run_id="r",
        model="m",
        variant="base",
        corpus="corpus",
        seed=42,
        program="P",
        attempt=attempt,
        recorded_stage=stage,
        stage=stage,
        cases_passed=0,
        cases_total=10,
        repeated_code=repeated,
        feedback_category=feedback,
        tags=[Tag(c) for c in cats],
    )


def outcomes(*attempts: AttemptDiagnosis) -> list[str]:
    return [o.outcome for o in repair_outcomes(attempts)]


def test_repair_outcomes() -> None:
    compile_err = diag(1, "compile", [f.C_IMPORT, f.C_IMPORT], f.C_IMPORT)
    assert outcomes(compile_err, diag(2, "run", [f.M_SPACING])) == [FIXED]
    assert outcomes(compile_err, diag(2, "compile", [f.C_IMPORT, f.C_TYPE])) == [REDUCED]
    assert outcomes(compile_err, diag(2, "compile", [f.C_IMPORT, f.C_IMPORT])) == [STAYED]
    assert outcomes(compile_err, diag(2, "compile", [f.C_IMPORT] * 2, repeated=True)) == [IDENTICAL]
    running = diag(1, "run", [f.M_ZEROS] * 4, f.M_ZEROS)
    assert outcomes(running, diag(2, "static_check", [f.FLOAT])) == [EARLIER]
    assert outcomes(running, diag(2, "passed", [])) == [FIXED]


def test_runtime_exceptions_count_as_one_category() -> None:
    before = diag(1, "run", ["runtime exception: NumberFormatException"], f.R_EXCEPTION)
    after = diag(2, "run", ["runtime exception: ArithmeticException"])
    assert outcomes(before, after) == [STAYED]


def test_category_counts() -> None:
    attempts, occurrences = category_counts(
        [diag(1, "run", [f.M_ZEROS, f.M_ZEROS, f.M_TEXT]), diag(2, "run", [f.M_ZEROS])]
    )
    assert attempts[f.M_ZEROS] == 2
    assert occurrences[f.M_ZEROS] == 3
    assert attempts[f.M_TEXT] == 1
