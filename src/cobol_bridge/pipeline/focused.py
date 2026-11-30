"""Repair feedback that names one cause (plan step 3).

The default ("full") feedback for a translation that runs but prints the wrong
output is the unified diff of the first failing case. The "focused" feedback
instead looks at every failing case and reports one problem:

- the most common one: the (error kind, COBOL field) pair seen in the most
  failing cases, classified with the same rules as the failure report;
- named precisely: the output line, the columns, and the COBOL item and PIC
  that printed them, traced from the DISPLAY/WRITE layout;
- with what already works: how many cases match, and which.

Only the feedback for the run stage changes. Compile errors, floating-point
rejections and missing code are reported as before, so a run with focused
feedback differs from one without in exactly this.
"""

from __future__ import annotations

import difflib
from collections.abc import Iterator
from dataclasses import dataclass

from cobol_bridge.inputs.layout import Layout, Segment, blame, first_column
from cobol_bridge.pipeline.compare import normalize
from cobol_bridge.pipeline.verify import Baseline, CaseResult, VerifyResult
from cobol_bridge.report import failures as f

FULL = "full"
FOCUSED = "focused"
FEEDBACK = (FULL, FOCUSED)

_MAX_PASSING_NAMES = 8
_DETAIL_LINES = 12

# What each kind of wrong line means, said to the model.
_KIND_TEXT = {
    f.M_SPACING: "the right characters with the wrong spacing or field width",
    f.M_ZEROS: "leading zeros or a sign printed differently",
    f.M_SCALE: "the right digits with the decimal point, scale or digit grouping wrong",
    f.M_NUMBER: "a wrong numeric value",
    f.M_TEXT: "wrong text (a different message, or a different branch taken)",
    f.M_LINES: "a line missing or extra",
    f.R_TIMEOUT: "the program did not finish in time (an endless loop, or waiting for input)",
}


@dataclass(frozen=True)
class Problem:
    """One wrong thing in one failing case."""

    category: str  # failures.* category (runtime exceptions keep their class name)
    case: CaseResult
    line: int = 0  # 1-based output line, 0 when not about one line
    expected: str | None = None  # COBOL's line; None if Java printed an extra line
    actual: str | None = None  # Java's line; None if Java left the line out
    column: int = 0  # 0-based first differing column
    segment: Segment | None = None  # the COBOL item blamed for that column

    @property
    def key(self) -> tuple[str, str, str]:
        """Problems with the same key are counted as one kind across cases."""
        seg = self.segment
        return self.category, seg.name if seg else "", (seg.pic or "") if seg else ""


def line_problems(case: CaseResult, expected: bytes, layouts: list[Layout]) -> Iterator[Problem]:
    """Every differing line of a mismatching case, aligned as the diagnosis does."""
    exp, act = normalize(expected), normalize(case.actual)
    matcher = difflib.SequenceMatcher(a=exp, b=act, autojunk=False)
    for op, i1, i2, j1, j2 in matcher.get_opcodes():
        if op == "equal":
            continue
        pairs = list(zip(exp[i1:i2], act[j1:j2], strict=False))
        for k, (e, a) in enumerate(pairs):
            col = first_column(e, a)
            seg = blame(layouts, e, col)
            yield Problem(f.classify_lines(e, a), case, i1 + k + 1, e, a, col, seg)
        for k, e in enumerate(exp[i1 + len(pairs) : i2]):
            yield Problem(f.M_LINES, case, i1 + len(pairs) + k + 1, e, None)
        for a in act[j1 + len(pairs) : j2]:
            # An extra line sits where COBOL's next line would be.
            yield Problem(f.M_LINES, case, i1 + len(pairs) + 1, None, a)


def case_problems(case: CaseResult, baseline: Baseline, layouts: list[Layout]) -> list[Problem]:
    if case.kind == "mismatch":
        return list(line_problems(case, baseline.outputs[case.name], layouts))
    if case.kind == "runtime_error":
        return [Problem(f.classify_runtime(case.detail), case)]
    if case.kind == "timeout":
        return [Problem(f.R_TIMEOUT, case)]
    return []


def most_common(vr: VerifyResult, baseline: Baseline, layouts: list[Layout]) -> tuple[Problem, int]:
    """The problem seen in the most failing cases (ties: the first seen), and that count."""
    cases_with: dict[tuple[str, str, str], set[str]] = {}
    first: dict[tuple[str, str, str], Problem] = {}
    for case in vr.cases:
        if case.passed or case.kind == "skipped":
            continue
        for p in case_problems(case, baseline, layouts):
            cases_with.setdefault(p.key, set()).add(case.name)
            first.setdefault(p.key, p)
    if not first:
        raise ValueError("focused feedback requested for a translation with no failing case")
    best = max(first, key=lambda k: len(cases_with[k]))  # max keeps the first of equals
    return first[best], len(cases_with[best])


def _where(p: Problem) -> str:
    seg = p.segment
    if seg is None:
        return f"The first wrong character is in column {p.column + 1}."
    cols = f"column {seg.start + 1}" if seg.width == 1 else f"columns {seg.start + 1}-{seg.end}"
    if seg.pic is None and seg.literal is not None:
        return f"It is in the literal {seg.name}, {cols} of the COBOL line."
    pic = f" PIC {seg.pic}" if seg.pic else ""
    return (
        f"COBOL prints {cols} of this line from {seg.name}{pic} "
        f"({seg.width} character{'s' if seg.width != 1 else ''}); "
        f"the first wrong character is in column {p.column + 1}."
    )


def _shown_lines(p: Problem) -> str:
    """The line pair as a small diff, so the failure report can classify this feedback too."""
    out = []
    if p.expected is not None:
        out.append(f"-{p.expected}")
    if p.actual is not None:
        out.append(f"+{p.actual}")
    return "\n".join(out)


def _describe(p: Problem) -> str:
    if p.category.startswith(f.R_EXCEPTION):
        detail = "\n".join(p.case.detail.strip().splitlines()[:_DETAIL_LINES])
        return f"The program stops with an exception:\n```\n{detail}\n```"
    if p.category == f.R_TIMEOUT:
        return "The program did not finish in time."
    what = (
        "COBOL prints this line and your program leaves it out"
        if p.actual is None
        else "your program prints this extra line"
        if p.expected is None
        else "COBOL and your program print this line differently"
    )
    text = (
        f"Output line {p.line}: {what} (lines starting '-' are COBOL's, '+' yours):\n"
        f"```diff\n{_shown_lines(p)}\n```"
    )
    if p.expected is not None and p.actual is not None:
        text += "\n" + _where(p)
    return text


def focused_feedback(vr: VerifyResult, baseline: Baseline, layouts: list[Layout]) -> str:
    """The focused repair prompt for a translation that ran but did not match on every case."""
    problem, n = most_common(vr, baseline, layouts)
    failing = [c for c in vr.cases if not c.passed]
    passing = [c.name for c in vr.cases if c.passed]
    kind = (
        "the program crashes"
        if problem.category.startswith(f.R_EXCEPTION)
        else _KIND_TEXT.get(problem.category, problem.category)
    )
    what = "input (record lines as they appear in each file)" if problem.case.has_files else "input"
    parts = [
        f"The Java program compiled and ran. Its output matches COBOL on {vr.passed} of "
        f"{vr.total} test inputs and differs on {len(failing)}.",
        f"Fix this one problem first. It appears in {n} of the {len(failing)} failing inputs: "
        f"{kind}.",
        f"For this {what}:\n```\n{problem.case.shown}\n```\n{_describe(problem)}",
    ]
    if passing:
        shown = ", ".join(passing[:_MAX_PASSING_NAMES])
        more = len(passing) - _MAX_PASSING_NAMES
        parts.append(
            f"These inputs already match COBOL exactly: {shown}"
            + (f" and {more} more" if more > 0 else "")
            + ". Keep what makes them work."
        )
    parts.append(
        "Change only what this problem needs, and return the complete corrected program in "
        "one ```java block."
    )
    return "\n\n".join(parts)
