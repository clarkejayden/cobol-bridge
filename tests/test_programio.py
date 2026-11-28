"""COPY expansion and the file I/O a program declares."""

from __future__ import annotations

from pathlib import Path

import pytest

from cobol_bridge.inputs.generator import generate_cases
from cobol_bridge.inputs.picparse import UnsupportedInput
from cobol_bridge.inputs.programio import expand_copybooks, program_io

HEAD = """\
       IDENTIFICATION DIVISION.
       PROGRAM-ID. T.
       ENVIRONMENT DIVISION.
       INPUT-OUTPUT SECTION.
       FILE-CONTROL.
{selects}
       DATA DIVISION.
       FILE SECTION.
       FD  IN-FILE.
       01  IN-REC.
           05  IN-KEY               PIC X(3).
               88  GOOD-KEY         VALUE "AAA".
           05  IN-AMT               PIC 9(3)V99.
       FD  OUT-FILE.
       01  OUT-REC                  PIC X(20).
       WORKING-STORAGE SECTION.
       01  PARM                     PIC 9(2).
       PROCEDURE DIVISION.
{body}
           STOP RUN.
"""
SELECTS = """\
           SELECT IN-FILE ASSIGN TO "INFILE"
               ORGANIZATION IS LINE SEQUENTIAL.
           SELECT OUT-FILE ASSIGN TO "OUTFILE"
               ORGANIZATION IS LINE SEQUENTIAL."""


def program(
    body: str = "           OPEN INPUT IN-FILE OUTPUT OUT-FILE", selects: str = SELECTS
) -> str:
    return HEAD.format(selects=selects, body=body)


def test_files_modes_and_record_layout() -> None:
    io = program_io(program())
    assert io.stdin_record is None
    (inp,) = io.inputs
    (out,) = io.outputs
    assert (inp.select, inp.assign, inp.record, inp.record_length) == (
        "IN-FILE",
        "INFILE",
        "IN-REC",
        8,
    )
    assert [f.name for f in inp.fields] == ["IN-KEY", "IN-AMT"]
    assert (out.assign, out.record) == ("OUTFILE", "OUT-REC")


def test_stdin_record_alongside_files() -> None:
    io = program_io(
        program("           ACCEPT PARM\n           OPEN INPUT IN-FILE OUTPUT OUT-FILE")
    )
    assert io.stdin_record is not None and io.stdin_record[0] == "PARM"


@pytest.mark.parametrize(
    ("selects", "body", "message"),
    [
        (SELECTS.replace('"INFILE"', "INFILE"), None, "must be a literal"),
        (SELECTS.replace('"INFILE"', '"../x"'), None, "plain file name"),
        (SELECTS.replace("LINE SEQUENTIAL", "SEQUENTIAL", 1), None, "LINE SEQUENTIAL"),
        (SELECTS, "           OPEN INPUT IN-FILE EXTEND OUT-FILE", "EXTEND"),
    ],
)
def test_unsupported_io_is_rejected(selects: str, body: str | None, message: str) -> None:
    src = program(body or "           OPEN INPUT IN-FILE OUTPUT OUT-FILE", selects)
    with pytest.raises(UnsupportedInput, match=message):
        program_io(src)


def test_file_cases_cover_empty_boundary_and_conditions() -> None:
    cases = {c.name: c for c in generate_cases(program(), seed=1, program="T")}
    assert cases["empty"].files == (("INFILE", b""),)
    assert cases["zeros"].files == (("INFILE", b"   00000\n"),)
    assert "IN-KEY=AAA" in cases
    assert all(c.stdin == b"" for c in cases.values())
    assert any(c.files[0][1].count(b"\n") > 3 for c in cases.values())
    assert generate_cases(program(), seed=1, program="T") == list(cases.values())


def test_copy_expansion(tmp_path: Path) -> None:
    (tmp_path / "INNER.cpy").write_text("           05  B  PIC X.\n")
    (tmp_path / "OUTER.cpy").write_text("       01  A.\n           COPY INNER.\n")
    src = "       DATA DIVISION.\n           COPY OUTER.\n"
    expanded = expand_copybooks(src, [tmp_path])
    assert expanded.source.splitlines()[1:] == ["       01  A.", "           05  B  PIC X."]
    assert [c.name for c in expanded.copybooks] == ["OUTER", "INNER"]


def test_copy_errors(tmp_path: Path) -> None:
    (tmp_path / "X.cpy").write_text("           05 B PIC X.\n")
    with pytest.raises(UnsupportedInput, match="not found"):
        expand_copybooks("           COPY MISSING.\n", [tmp_path])
    with pytest.raises(UnsupportedInput, match="only plain COPY"):
        expand_copybooks("           COPY X REPLACING ==B== BY ==C==.\n", [tmp_path])
    (tmp_path / "LOOP.cpy").write_text("           COPY LOOP.\n")
    with pytest.raises(UnsupportedInput, match="nested too deeply"):
        expand_copybooks("           COPY LOOP.\n", [tmp_path])
