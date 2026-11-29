"""Sort failed attempts into categories, from the artifacts each run saved.

Every failed attempt left an ``attempt-N.feedback.txt``: the compiler errors,
the floating-point lines, the run-time exception, or a diff of the first
failing test case. The category comes from that text alone:

* no code / aborted generation, floating point (the static check);
* compile errors by javac message (unknown symbol, type error, syntax, ...);
* run-time exceptions by exception class;
* output mismatches by comparing the first differing line pair of the diff:
  only spacing differs, leading zeros dropped, the same digits with the
  decimal point or grouping moved, other numbers wrong, text wrong, or lines
  missing / extra.

The mismatch rules are heuristics over the *first* differing line of the
*first* failing case, so a category is the most visible symptom, not a full
diagnosis. Each rule is unit-tested on real diffs.
"""

from __future__ import annotations

import re
from collections import Counter
from dataclasses import dataclass
from pathlib import Path
from typing import Any

Record = dict[str, Any]

# Category names, in the order they are reported.
NO_CODE = "no code in answer"
ABORTED = "generation aborted (repetition)"
FLOAT = "used floating point"
C_IMPORT = "compile: missing import"
C_UNDECLARED = "compile: undeclared or out-of-scope variable"
C_REDECLARED = "compile: variable declared twice"
C_METHOD = "compile: method that does not exist (invented or wrong type)"
C_SYMBOL = "compile: unknown symbol, other"
C_TYPE = "compile: type error"
C_SYNTAX = "compile: malformed Java"
C_DUPLICATE = "compile: redefined the Pic helper"
C_OTHER = "compile: other"
R_EXCEPTION = "runtime exception"
R_TIMEOUT = "timeout"
M_LINES = "output: lines missing or extra"
M_SPACING = "output: spacing / field width"
M_ZEROS = "output: leading zeros or sign wrong"
M_SCALE = "output: same digits, decimal point or grouping wrong"
M_NUMBER = "output: wrong numeric value"
M_TEXT = "output: wrong text"
OTHER = "other"

ORDER = [
    NO_CODE,
    ABORTED,
    FLOAT,
    C_IMPORT,
    C_UNDECLARED,
    C_REDECLARED,
    C_METHOD,
    C_SYMBOL,
    C_TYPE,
    C_SYNTAX,
    C_DUPLICATE,
    C_OTHER,
    R_EXCEPTION,
    R_TIMEOUT,
    M_LINES,
    M_SPACING,
    M_ZEROS,
    M_SCALE,
    M_NUMBER,
    M_TEXT,
    OTHER,
]

_SYNTAX = (
    "expected",
    "illegal character",
    "illegal start",
    "unclosed",
    "not a statement",
    "reached end of file while parsing",
    "unnamed classes",  # code outside any class
)
_TYPE = (
    "incompatible types",
    "bad operand",
    "cannot be dereferenced",
    "cannot be applied",
    "no suitable constructor",
    "no suitable method",
    "array required",
)


# Standard-library classes a translation commonly uses: "cannot find symbol" on one of
# these means the import is missing, not that the class was invented.
JDK_CLASSES = frozenset(
    [
        "BigDecimal",
        "BigInteger",
        "RoundingMode",
        "MathContext",
        "BufferedReader",
        "BufferedWriter",
        "InputStreamReader",
        "FileReader",
        "FileWriter",
        "PrintWriter",
        "IOException",
        "File",
        "Files",
        "Path",
        "Paths",
        "List",
        "ArrayList",
        "Map",
        "HashMap",
        "LinkedHashMap",
        "Set",
        "HashSet",
        "Arrays",
        "Collections",
        "Scanner",
        "StandardCharsets",
        "Locale",
        "DecimalFormat",
        "NumberFormat",
        "Stream",
        "Collectors",
        "Optional",
    ]
)
_SYMBOL = re.compile(r"symbol:\s+(class|variable|method)\s+(\w+)")


def classify_symbol(errors: str) -> str:
    """Sub-category of javac's first "cannot find symbol" error, from its symbol: line."""
    lines = errors.splitlines()
    start = next((i for i, line in enumerate(lines) if "cannot find symbol" in line), 0)
    m = next((m for line in lines[start : start + 5] if (m := _SYMBOL.search(line))), None)
    if m is None:
        return C_SYMBOL
    kind, name = m.groups()
    if kind in ("class", "variable") and name in JDK_CLASSES:
        return C_IMPORT
    if kind == "variable":
        return C_UNDECLARED
    if kind == "method":
        return C_METHOD
    return C_SYMBOL


def classify_compile(errors: str) -> str:
    first = next((line for line in errors.splitlines() if "error:" in line), errors)
    if "duplicate class: Pic" in first:
        return C_DUPLICATE
    if "cannot find symbol" in first:
        return classify_symbol(errors)
    if "does not exist" in first:
        return C_IMPORT if "package" in first else C_SYMBOL
    if "is already defined" in first:
        return C_REDECLARED
    if any(k in first for k in _TYPE):
        return C_TYPE
    if any(k in first for k in _SYNTAX):
        return C_SYNTAX
    return C_OTHER


def _diff_block(text: str) -> list[str]:
    m = re.search(r"```diff\n(.*?)```", text, re.DOTALL)
    return m.group(1).splitlines() if m else []


def first_difference(diff: list[str]) -> tuple[list[str], list[str]]:
    """Expected ('-') and actual ('+') lines of the first changed run in a unified diff."""
    expected: list[str] = []
    actual: list[str] = []
    started = False
    for line in diff:
        if line.startswith(("---", "+++", "@@")):
            if started:
                break
            continue
        if line.startswith("-"):
            expected.append(line[1:])
            started = True
        elif line.startswith("+"):
            actual.append(line[1:])
            started = True
        elif started:
            break
    return expected, actual


def _squash_zeros(s: str) -> str:
    """Drop leading zeros and + signs of every number and collapse spacing."""
    s = re.sub(r"\+(?=\d)", "", s)
    s = re.sub(r"(?<![\d.,])0+(?=\d)", "", s)
    return " ".join(s.split())


def _has_digits(s: str) -> bool:
    return bool(re.search(r"\d", s))


def _digits(s: str) -> str:
    return re.sub(r"[^0-9]", "", s).lstrip("0")


def _words(s: str) -> list[str]:
    return re.findall(r"[A-Za-z]+", s)


def _same_digits(expected: str, actual: str) -> bool:
    """The same significant digits, e.g. 36,796.64 vs 3679664.00 or 0.00 vs 0."""
    if not (_has_digits(expected) and _has_digits(actual)):
        return False
    return _digits(expected).rstrip("0") == _digits(actual).rstrip("0")


def classify_lines(expected: str, actual: str) -> str:
    """Category for one differing line pair (expected from COBOL, actual from Java)."""
    if "".join(expected.split()) == "".join(actual.split()):
        return M_SPACING
    if _squash_zeros(expected) == _squash_zeros(actual):
        return M_ZEROS
    if _words(expected) != _words(actual):
        return M_TEXT
    if not _has_digits(expected) and not _has_digits(actual):
        return M_TEXT  # same words, different non-numeric content
    if _same_digits(expected, actual):
        return M_SCALE
    return M_NUMBER


def _shifted(expected: list[str], actual: list[str]) -> bool:
    """True if one side's first line belongs further down the other: a line is missing."""

    def match(a: str, b: str) -> bool:
        return _words(a) == _words(b) and bool(_words(a))

    return any(match(actual[0], e) for e in expected[1:]) or any(
        match(expected[0], a) for a in actual[1:]
    )


def classify_mismatch(feedback: str) -> str:
    expected, actual = first_difference(_diff_block(feedback))
    if not expected or not actual:
        return M_LINES
    first = classify_lines(expected[0], actual[0])
    if first == M_TEXT and _shifted(expected, actual):
        return M_LINES
    return first


def classify_runtime(feedback: str) -> str:
    m = re.search(r"Exception in thread \"main\" ([\w.$]+)", feedback)
    return f"{R_EXCEPTION}: {m.group(1).rsplit('.', 1)[-1]}" if m else R_EXCEPTION


def classify(stage: str, failure: str, feedback: str) -> str:
    """Category of one failed attempt from its recorded stage, summary and feedback."""
    if failure.startswith("generation aborted"):
        return ABORTED
    if stage == "no_code":
        return NO_CODE
    if stage == "static_check":
        return FLOAT
    if stage == "compile":
        return classify_compile(feedback or failure)
    if "timeout" in failure:
        return R_TIMEOUT
    if "runtime_error" in failure:
        return classify_runtime(feedback)
    if "mismatch" in failure:
        return classify_mismatch(feedback)
    return OTHER


@dataclass(frozen=True)
class Failure:
    run_id: str
    model: str
    program: str
    attempt: int
    final: bool
    category: str


def failures(records: list[Record], artifacts: Path) -> list[Failure]:
    """Every failed attempt of the given records, categorised from its feedback file."""
    out: list[Failure] = []
    for r in records:
        log = r["attempt_log"]
        for a in log:
            if a["stage"] == "passed":
                continue
            fb = artifacts / r["run_id"] / r["program"] / f"attempt-{a['attempt']}.feedback.txt"
            text = fb.read_text(encoding="utf-8") if fb.exists() else ""
            out.append(
                Failure(
                    r["run_id"],
                    r["model"],
                    r["program"],
                    a["attempt"],
                    a["attempt"] == len(log),
                    classify(a["stage"], a["failure"], text),
                )
            )
    return out


def _bucket(category: str) -> str:
    return R_EXCEPTION if category.startswith(R_EXCEPTION) else category


def counts(items: list[Failure], final_only: bool = False) -> Counter[str]:
    return Counter(_bucket(f.category) for f in items if f.final or not final_only)


def render_table(columns: list[tuple[str, list[Failure]]], final_only: bool = False) -> str:
    """Markdown table: one row per category, one column per (label, failures)."""
    tallies = [counts(items, final_only) for _, items in columns]
    rows = [c for c in ORDER if any(t[c] for t in tallies)]
    head = "| | " + " | ".join(label for label, _ in columns) + " |"
    sep = "|---|" + "---|" * len(columns)
    body = [f"| {c} | " + " | ".join(str(t[c] or "") for t in tallies) + " |" for c in rows]
    total = "| **total** | " + " | ".join(str(sum(t.values())) for t in tallies) + " |"
    return "\n".join([head, sep, *body, total])
