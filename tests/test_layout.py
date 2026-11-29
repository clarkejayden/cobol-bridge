"""Output layouts: which COBOL item printed which columns."""

from __future__ import annotations

from pathlib import Path

import pytest

from cobol_bridge.inputs.generator import generate_cases
from cobol_bridge.inputs.layout import (
    blame,
    display_width,
    first_column,
    output_layouts,
    pic_class,
    storage_width,
)
from cobol_bridge.inputs.picparse import Item
from cobol_bridge.inputs.programio import expand_copybooks, program_io
from cobol_bridge.pipeline.verify import cobol_baseline
from cobol_bridge.sandbox.programs import compile_cobol
from cobol_bridge.sandbox.runner import workspace
from cobol_bridge.sandbox.toolchain import Toolchain

CORPUS = Path(__file__).resolve().parents[1] / "corpus"


def fixed(*lines: str) -> str:
    return "".join(f"       {line}\n" for line in lines)


PROGRAM = fixed(
    "IDENTIFICATION DIVISION.",
    "PROGRAM-ID. T.",
    "DATA DIVISION.",
    "WORKING-STORAGE SECTION.",
    "01  WS-NAME             PIC X(6) VALUE 'AB'.",
    "01  WS-N                PIC 9(2) VALUE 7.",
    "01  WS-AMT              PIC -Z,ZZ9.99 VALUE -12.5.",
    "01  WS-TAB.",
    "    05  WS-ITEM         PIC X(3) OCCURS 2 TIMES.",
    "01  WS-LINE.",
    "    05  L-ID            PIC X(4) VALUE 'ID'.",
    "    05  FILLER          PIC X(2) VALUE SPACES.",
    "    05  L-QTY           PIC S9(3) VALUE -5.",
    "    05  L-ALT REDEFINES L-QTY PIC X(3).",
    "    05  FILLER          PIC X(3) VALUE ' OK'.",
    "PROCEDURE DIVISION.",
    "    DISPLAY 'NAME [' WS-NAME '] N ' WS-N",
    "    DISPLAY 'AMT' SPACE WS-AMT",
    "    DISPLAY 'ITEM ' WS-ITEM (2) ' CODE ' WS-NAME(1:2)",
    "    DISPLAY WS-LINE",
    "    STOP RUN.",
)


def test_layouts_follow_the_display_statements() -> None:
    layouts = output_layouts(PROGRAM)
    assert [lay.statement for lay in layouts] == [
        "DISPLAY 'NAME [' WS-NAME '] N ' WS-N",
        "DISPLAY 'AMT' SPACE WS-AMT",
        "DISPLAY 'ITEM ' WS-ITEM (2) ' CODE ' WS-NAME (1:2)",
        "DISPLAY WS-LINE",
    ]
    first = layouts[0]
    assert [(s.name, s.start, s.width) for s in first.segments] == [
        ("'NAME ['", 0, 6),
        ("WS-NAME", 6, 6),
        ("'] N '", 12, 4),
        ("WS-N", 16, 2),
    ]
    assert [(s.name, s.width) for s in layouts[2].segments][1:] == [
        ("WS-ITEM(2)", 3),
        ("' CODE '", 6),
        ("WS-NAME(1:2)", 2),
    ]
    # A group prints its storage: the REDEFINES is skipped, the signed field is 3 bytes.
    group = layouts[3].segments
    assert [(s.name, s.start, s.width, s.literal) for s in group] == [
        ("L-ID", 0, 4, None),
        ("FILLER", 4, 2, "  "),
        ("L-QTY", 6, 3, None),
        ("FILLER", 9, 3, " OK"),
    ]


@pytest.mark.parametrize(
    ("pic", "usage", "display", "storage"),
    [
        ("9(3)V99", "DISPLAY", 6, 5),
        ("S9(3)V99", "DISPLAY", 7, 5),
        ("S9(3)", "DISPLAY", 4, 3),
        ("9(3)", "COMP-3", 3, 2),
        ("S9(4)", "COMP", 5, 2),
        ("X(5)", "DISPLAY", 5, 5),
        ("-Z,ZZ9.99", "DISPLAY", 9, 9),
        ("ZZ9.99CR", "DISPLAY", 8, 8),
    ],
)
def test_widths(pic: str, usage: str, display: int, storage: int) -> None:
    item = Item(level=1, name="X", pic=pic, usage=usage)
    assert display_width(item) == display
    assert storage_width(item) == storage


LAYOUTS = output_layouts(PROGRAM)


@pytest.mark.parametrize(
    ("expected", "actual", "field"),
    [
        # A numeric field without its leading zero.
        ("NAME [AB    ] N 07", "NAME [AB    ] N 7", "WS-N"),
        # An alphanumeric field printed too wide: the first wrong column is the "]" literal.
        ("NAME [AB    ] N 07", "NAME [AB     ] N 07", "WS-NAME"),
        # Trimmed: the wrong column is in the literal's leading space.
        ("NAME [AB    ] N 07", "NAME [AB] N 07", "WS-NAME"),
        # A separator space before an edited field: the field's padding is wrong.
        ("AMT   -12.50", "AMT -12.50", "WS-AMT"),
        # A group line traced through its elementary items.
        ("ID    00u OK", "ID    -5 OK", "L-QTY"),
    ],
)
def test_blame(expected: str, actual: str, field: str) -> None:
    seg = blame(LAYOUTS, expected, first_column(expected, actual))
    assert seg is not None
    assert seg.name == field


def test_wrong_message_blames_the_literal() -> None:
    expected, actual = "NAME [AB    ] N 07", "TOTAL 07"
    seg = blame(LAYOUTS, expected, first_column(expected, actual))
    assert seg is not None
    assert pic_class(seg).startswith("literal")


def test_untraceable_line() -> None:
    assert blame(LAYOUTS, "SOMETHING ELSE ENTIRELY, MUCH LONGER THAN ANY LAYOUT", "x") is None


@pytest.mark.toolchain
def test_widths_match_gnucobol(toolchain: Toolchain) -> None:
    """The printed DISPLAY lines are exactly as wide as their layouts."""
    with workspace(toolchain.search_path()) as ws:
        outcome = compile_cobol(ws, toolchain, PROGRAM)
        assert outcome.program is not None, outcome.diagnostics
        lines = outcome.program.run(b"").stdout.decode().splitlines()
    assert [len(line) for line in lines] == [lay.width for lay in LAYOUTS]
    assert lines[3] == "ID    00u OK"  # overpunched sign in a group


@pytest.mark.toolchain
@pytest.mark.parametrize(
    "path",
    sorted(CORPUS.glob("*.cbl")) + sorted((CORPUS / "batch").glob("*.cbl")),
    ids=lambda p: p.stem,
)
def test_every_corpus_column_is_traced(path: Path, toolchain: Toolchain) -> None:
    source = expand_copybooks(path.read_text(), [path.parent / "copybooks"]).source
    io = program_io(source)
    cases = generate_cases(source, seed=42, program=path.stem, io=io)
    baseline = cobol_baseline(source, cases, toolchain, tuple(s.assign for s in io.outputs))
    layouts = output_layouts(source)
    for out in baseline.outputs.values():
        for line in out.decode().splitlines():
            if line.startswith("==="):
                continue
            untraced = [c for c in range(len(line)) if blame(layouts, line, c) is None]
            assert not untraced, (line, untraced)
