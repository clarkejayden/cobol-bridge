"""What a program reads and writes: an ACCEPTed stdin record and/or sequential files.

Phase 3 programs use copybooks and LINE SEQUENTIAL files. This module

* expands ``COPY name.`` statements from a list of copybook directories, so the
  rest of the toolchain (parser, cobc, the prompt) sees one complete source;
* reads ``SELECT file ASSIGN TO "NAME"`` entries, the FD record of each file and
  the ``OPEN`` mode it is used with.

Files are named by their ASSIGN literal and live in the program's working
directory. Only what the generator and verifier can handle faithfully is
accepted: literal ASSIGN names, LINE SEQUENTIAL organisation, OPEN INPUT or
OUTPUT, and COPY without REPLACING; anything else raises UnsupportedInput.
"""

from __future__ import annotations

import re
from dataclasses import dataclass, field
from pathlib import Path

from cobol_bridge.inputs.picparse import (
    Field,
    UnsupportedInput,
    _division,
    _entries,
    accepted_record,
    flatten,
    parse_data_division,
    source_text,
)

MAX_COPY_DEPTH = 5
_COPY = re.compile(r"^\s*COPY\s+([A-Z0-9][A-Z0-9-]*)\s*(.*?)\s*\.\s*$", re.IGNORECASE)
_SELECT = re.compile(
    r"\bSELECT\s+(?:OPTIONAL\s+)?([A-Z0-9][A-Z0-9-]*)\s+ASSIGN\s+(?:TO\s+)?"
    r"(\"[^\"]*\"|'[^']*'|[A-Z0-9][A-Z0-9-]*)(.*?)\.(?:\s|$)",
    re.IGNORECASE | re.DOTALL,
)
_MODES = {"INPUT", "OUTPUT", "EXTEND", "I-O"}


@dataclass(frozen=True)
class Copybook:
    name: str
    text: str


@dataclass(frozen=True)
class Expanded:
    """A source with its COPY statements replaced, and the copybooks it used."""

    source: str
    copybooks: tuple[Copybook, ...] = ()


@dataclass(frozen=True)
class FileSpec:
    """A sequential file the program reads or writes."""

    select: str  # the COBOL file name, e.g. EMP-FILE
    assign: str  # the file on disk, e.g. EMPFILE
    mode: str  # "input" or "output"
    record: str  # the FD's record name
    fields: tuple[Field, ...] = ()  # record layout (input files only)

    @property
    def record_length(self) -> int:
        return sum(f.length for f in self.fields)


@dataclass(frozen=True)
class ProgramIO:
    """Everything a program consumes and produces besides its source."""

    stdin_record: tuple[str, list[Field]] | None
    inputs: tuple[FileSpec, ...] = ()
    outputs: tuple[FileSpec, ...] = ()
    other: list[FileSpec] = field(default_factory=list)  # declared, never opened

    @property
    def uses_files(self) -> bool:
        return bool(self.inputs or self.outputs)


# --------------------------------------------------------------------------- COPY


def _find_copybook(name: str, dirs: list[Path]) -> Path:
    for d in dirs:
        for candidate in (name, f"{name}.cpy", f"{name}.CPY", f"{name.lower()}.cpy"):
            path = d / candidate
            if path.is_file():
                return path
    raise UnsupportedInput(f"copybook {name} not found in {[str(d) for d in dirs]}")


def expand_copybooks(source: str, dirs: list[Path], depth: int = 0) -> Expanded:
    """Replace each ``COPY name.`` line with the copybook's lines (recursively)."""
    if depth > MAX_COPY_DEPTH:
        raise UnsupportedInput("COPY nested too deeply")
    out: list[str] = []
    used: list[Copybook] = []
    for line in source.splitlines():
        code = line[7:72] if len(line) > 7 and line[6] not in "*/" else ""
        m = _COPY.match(code)
        if not m:
            out.append(line)
            continue
        name, rest = m.group(1).upper(), m.group(2)
        if rest:
            raise UnsupportedInput(f"COPY {name} {rest}: only plain COPY is supported")
        text = _find_copybook(name, dirs).read_text(encoding="utf-8")
        inner = expand_copybooks(text, dirs, depth + 1)
        used += [Copybook(name, text), *inner.copybooks]
        out.extend(inner.source.splitlines())
    unique = tuple({c.name: c for c in used}.values())
    return Expanded("\n".join(out) + "\n", unique)


# --------------------------------------------------------------------------- files


def _environment(text: str) -> str:
    upper = text.upper()
    start, end = upper.find("ENVIRONMENT DIVISION"), upper.find("DATA DIVISION")
    return text[start:end] if 0 <= start < end else ""


def _selects(text: str) -> dict[str, str]:
    """COBOL file name -> ASSIGN file name, for every SELECT."""
    found: dict[str, str] = {}
    for m in _SELECT.finditer(_environment(text)):
        name, target, clauses = m.group(1).upper(), m.group(2), m.group(3).upper()
        if target[0] not in "\"'":
            raise UnsupportedInput(f"{name}: ASSIGN TO {target} must be a literal file name")
        if not re.search(r"ORGANI[SZ]ATION\s+(IS\s+)?LINE\s+SEQUENTIAL", clauses):
            raise UnsupportedInput(f"{name}: only ORGANIZATION LINE SEQUENTIAL is supported")
        assign = target[1:-1]
        if not re.fullmatch(r"[A-Za-z0-9][A-Za-z0-9_.-]*", assign) or ".." in assign:
            raise UnsupportedInput(f"{name}: ASSIGN name {assign!r} must be a plain file name")
        found[name] = assign
    return found


def _fd_records(text: str) -> dict[str, str]:
    """FD file name -> name of its first level-01 record."""
    records: dict[str, str] = {}
    current: str | None = None
    for tokens in _entries(_division(text, "DATA")):
        head = tokens[0].upper() if tokens else ""
        if head in ("FD", "SD"):
            current = tokens[1].upper() if len(tokens) > 1 else None
        elif head in ("WORKING-STORAGE", "LOCAL-STORAGE", "LINKAGE"):
            current = None
        elif head in ("01", "1") and current is not None and current not in records:
            records[current] = tokens[1].upper()
    return records


def _open_modes(text: str, files: set[str]) -> dict[str, str]:
    """COBOL file name -> OPEN mode, from every OPEN statement."""
    tokens = [t.rstrip(".").upper() for t in _division(text, "PROCEDURE").split()]
    modes: dict[str, str] = {}
    for i, tok in enumerate(tokens):
        if tok != "OPEN":
            continue
        mode: str | None = None
        for t in tokens[i + 1 :]:
            if t in _MODES:
                mode = t
            elif t in files and mode is not None:
                if modes.get(t, mode) != mode:
                    raise UnsupportedInput(f"{t} is opened both {modes[t]} and {mode}")
                modes[t] = mode
            else:
                break
    for name, mode in modes.items():
        if mode not in ("INPUT", "OUTPUT"):
            raise UnsupportedInput(f"{name}: OPEN {mode} is not supported")
    return modes


def program_io(source: str) -> ProgramIO:
    """The stdin record (if the program ACCEPTs one) and the files it opens.

    ``source`` must already have its copybooks expanded.
    """
    text = source_text(source)
    selects = _selects(text)
    if not selects:
        return ProgramIO(stdin_record=accepted_record(source))
    stdin: tuple[str, list[Field]] | None
    try:
        stdin = accepted_record(source)
    except UnsupportedInput as exc:
        if "found none" not in str(exc):
            raise
        stdin = None
    records = _fd_records(text)
    items = parse_data_division(source)
    modes = _open_modes(text, set(selects))
    inputs: list[FileSpec] = []
    outputs: list[FileSpec] = []
    other: list[FileSpec] = []
    for name, assign in selects.items():
        if name not in records:
            raise UnsupportedInput(f"{name}: no FD record found")
        record = records[name]
        mode = modes.get(name, "")
        if mode == "INPUT":
            fields = tuple(flatten(items[record]))
            inputs.append(FileSpec(name, assign, "input", record, fields))
        elif mode == "OUTPUT":
            outputs.append(FileSpec(name, assign, "output", record))
        else:
            other.append(FileSpec(name, assign, "", record))
    return ProgramIO(stdin, tuple(inputs), tuple(outputs), other)
