"""The failure classifier, on diffs and errors taken from real runs."""

from __future__ import annotations

import pytest

from cobol_bridge.report import failures as F


def feedback(expected: list[str], actual: list[str]) -> str:
    lines = ["--- expected (COBOL)", "+++ actual (Java)", "@@ -1 +1 @@"]
    lines += [f"-{e}" for e in expected] + [f"+{a}" for a in actual]
    return "The output differs:\n```diff\n" + "\n".join(lines) + "\n```\n"


@pytest.mark.parametrize(
    ("expected", "actual", "category"),
    [
        # INTEREST, qwen: unedited PIC 99
        (["YEARS     00"], ["YEARS     0"], F.M_ZEROS),
        # LOAN, qwen
        (["INVALID TERM: 000"], ["INVALID TERM: 0"], F.M_ZEROS),
        # INTEREST, qwen: edited field not kept at full width
        (["PRINCIPAL                 0.00"], ["PRINCIPAL 0.00"], F.M_SPACING),
        # SALESTAX, qwen: implied decimal point ignored
        (["SUBTOTAL  36,796.64"], ["SUBTOTAL 3679664.00"], F.M_SCALE),
        # SALESTAX, qwen: wrong rate looked up
        (["STATE    CA  RATE  7.25%"], ["STATE    CA  RATE 67.00%"], F.M_NUMBER),
        # NAMES, qwen: string handling lost the content
        (["ENTRY    [,  ()       ]"], ["ENTRY    []"], F.M_TEXT),
        # GRADE, tiny-h: wrong branch taken
        (
            ["   SCORE 000 GRADE F REMARK LOW ATTENDANCE"],
            [" SCORE 0 GRADE F REMARK FAIL"],
            F.M_TEXT,
        ),
        # PAYROLL, qwen: alphanumeric fields not padded
        (
            ["EMPLOYEE        REJECTED: BAD STATUS [ ]"],
            ["EMPLOYEE  REJECTED: BAD STATUS []"],
            F.M_SPACING,
        ),
        # LEDGER, qwen: signed unedited field printed as a plain number
        (["OPENING +0000000.00"], ["OPENING 0.00"], F.M_ZEROS),
        # INTEREST, tiny-h: decimals and width dropped from an edited zero
        (["PRINCIPAL                 0.00"], ["PRINCIPAL 0"], F.M_SCALE),
        # CSVSPLIT, qwen: a count wrong, not only its zeros
        (["COMMAS 00 FIELDS 01"], ["COMMAS 0 FIELDS 0"], F.M_NUMBER),
        # CSVSPLIT, tiny-h: first line missing, the rest shifted up
        (
            ["COMMAS 00 FIELDS 01", "FIELD 1 LEN 40 [   ]"],
            ["FIELD 1 LEN 40 [      ]", "FIELD 2 LEN 0 [null]"],
            F.M_LINES,
        ),
        # LEDGER, qwen: header lines omitted
        (["ACCOUNT", "OPENING +0000000.00"], [], F.M_LINES),
    ],
)
def test_mismatch_categories(expected: list[str], actual: list[str], category: str) -> None:
    assert F.classify("run", "mismatch on 3/24 cases", feedback(expected, actual)) == category


@pytest.mark.parametrize(
    ("errors", "category"),
    [
        ("Main.java:95: error: cannot find symbol", F.C_SYMBOL),
        ("Main.java:7: error: package org.apache does not exist", F.C_IMPORT),
        (
            "Main.java:25: error: cannot find symbol\n  x\n  ^\n  symbol:   class BigDecimal",
            F.C_IMPORT,
        ),
        ("Main.java:9: error: cannot find symbol\n  symbol:   variable RoundingMode", F.C_IMPORT),
        ("Main.java:40: error: cannot find symbol\n  symbol:   variable wsRate", F.C_UNDECLARED),
        (
            "Main.java:28: error: cannot find symbol\n  symbol:   method contains(String)",
            F.C_METHOD,
        ),
        (
            "Main.java:30: error: cannot find symbol\n  symbol:   method padToLength(int)",
            F.C_METHOD,
        ),
        ("Main.java:79: error: incompatible types: BigDecimal[] cannot be converted", F.C_TYPE),
        ("Main.java:23: error: bad operand type int for unary operator '!'", F.C_TYPE),
        ("Main.java:122: error: int cannot be dereferenced", F.C_TYPE),
        ("Main.java:1: error: illegal character: '`'", F.C_SYNTAX),
        ("Main.java:44: error: ';' expected", F.C_SYNTAX),
        ("Pic.java:22: error: duplicate class: Pic", F.C_DUPLICATE),
        ("Main.java:22: error: variable x is already defined in method main", F.C_REDECLARED),
        ("Main.java:41: error: no suitable constructor found for BigDecimal(char)", F.C_TYPE),
        ("Main.java:41: error: no suitable method found for divide(BigDecimal,int)", F.C_TYPE),
        ("Main.java:12: error: array required, but String found", F.C_TYPE),
        ("Main.java:88: error: reached end of file while parsing", F.C_SYNTAX),
        ("Main.java:1: error: unnamed classes are a preview feature", F.C_SYNTAX),
        ("Main.java:5: error: modifier private not allowed here", F.C_OTHER),
    ],
)
def test_compile_categories(errors: str, category: str) -> None:
    assert F.classify("compile", "compile error", errors + "\n  more context") == category


def test_other_stages() -> None:
    assert F.classify("no_code", "generation aborted: token repeat limit", "") == F.ABORTED
    assert F.classify("no_code", "no Java code in answer", "") == F.NO_CODE
    assert F.classify("static_check", "floating point used (4 lines)", "") == F.FLOAT
    trace = 'Exception in thread "main" java.lang.NumberFormatException: For input'
    got = F.classify("run", "runtime_error on 24/24 cases", trace)
    assert got == f"{F.R_EXCEPTION}: NumberFormatException"
    assert F.classify("run", "timeout on 2/9 cases", "") == F.R_TIMEOUT
