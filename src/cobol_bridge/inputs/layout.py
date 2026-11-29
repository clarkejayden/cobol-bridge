"""Which COBOL field printed which columns of an output line.

Every ``DISPLAY`` statement and every ``WRITE`` of a record is turned into a
*layout*: the literals and data items it prints, each with its start column
and width. A wrong column in a translation's output can then be traced back
to the field that should have produced it, with its PIC.

Widths follow GnuCOBOL 3.2, checked with ``cobc``:

* ``DISPLAY`` of an elementary item: alphanumeric and edited items print their
  full PIC width; unedited numeric items print every digit, a ``.`` for ``V``
  and a leading sign for ``S`` (``S9(3)V99`` = ``-001.50``), whatever the usage.
* ``DISPLAY`` of a group, and ``WRITE``, print the storage bytes: an unedited
  numeric field takes one byte per digit (its sign is overpunched unless
  ``SEPARATE``), packed and binary fields their packed size.

Tracing is conservative. A line is traced only if a layout's literals sit at
exactly their columns in it and the line fits the layout's width; when the
best-matching layouts disagree about the field at a column, the column is
left untraced rather than guessed.
"""

from __future__ import annotations

import re
from collections.abc import Iterable
from dataclasses import dataclass

from cobol_bridge.inputs.picparse import (
    Item,
    _division,
    _expand_pic,
    parse_data_division,
    source_text,
)

_TOKEN = re.compile(r'"[^"]*"|\'[^\']*\'|\(|\)|[^\s"\'()]+')

# Tokens that end the operand list of a DISPLAY (the next statement or a clause).
_STOP = frozenset(
    [
        "ACCEPT",
        "ADD",
        "CALL",
        "CLOSE",
        "COMPUTE",
        "CONTINUE",
        "DELETE",
        "DISPLAY",
        "DIVIDE",
        "ELSE",
        "END",
        "EVALUATE",
        "EXIT",
        "GO",
        "GOBACK",
        "IF",
        "INITIALIZE",
        "INSPECT",
        "MOVE",
        "MULTIPLY",
        "OPEN",
        "PERFORM",
        "READ",
        "RELEASE",
        "RETURN",
        "REWRITE",
        "SEARCH",
        "SET",
        "SORT",
        "START",
        "STOP",
        "STRING",
        "SUBTRACT",
        "UNSTRING",
        "WHEN",
        "WRITE",
        "NOT",
        "AT",
        "ON",
        "INVALID",
        "UPON",
        "WITH",
        "NO",
    ]
)
_FIGURATIVE = {"SPACE": " ", "SPACES": " ", "ZERO": "0", "ZEROS": "0", "ZEROES": "0"}


@dataclass(frozen=True)
class Segment:
    """One printed piece: a literal, or a data item and the PIC it was printed with."""

    start: int
    width: int
    name: str  # the data item, or the literal in quotes
    pic: str | None = None  # None for literals and groups
    literal: str | None = None  # the exact text, when it is known in advance

    @property
    def end(self) -> int:
        return self.start + self.width


@dataclass(frozen=True)
class Layout:
    statement: str  # e.g. 'DISPLAY "TOTAL " OUT-TOTAL'
    segments: tuple[Segment, ...]
    complete: bool  # False if a later operand's width could not be worked out

    @property
    def width(self) -> int:
        return self.segments[-1].end if self.segments else 0


# --------------------------------------------------------------------------- widths


def _usage_bytes(item: Item, digits: int) -> int | None:
    if item.usage in ("COMP-3", "PACKED-DECIMAL"):
        return digits // 2 + 1
    if item.usage in ("COMP", "COMP-5", "BINARY", "COMPUTATIONAL"):
        return 2 if digits <= 4 else 4 if digits <= 9 else 8
    return None


def _numeric_parts(pic: str) -> tuple[int, bool, bool] | None:
    """(digits, has V, signed) of an unedited numeric PIC, None if edited or alphanumeric."""
    if not set(pic) <= set("S9V"):
        return None
    return pic.count("9"), "V" in pic, pic.startswith("S")


def display_width(item: Item) -> int | None:
    """Columns ``DISPLAY item`` prints for an elementary item."""
    if item.pic is None:
        return storage_width(item)
    pic = _expand_pic(item.pic)
    parts = _numeric_parts(pic)
    if parts is None:
        return len(pic.replace("V", ""))
    digits, has_v, signed = parts
    return digits + has_v + signed


def storage_width(item: Item) -> int | None:
    """Bytes the item occupies in its record (one OCCURS element)."""
    if item.children:
        total = 0
        for child in item.children:
            if child.redefines:
                continue
            w = storage_width(child)
            if w is None:
                return None
            total += w * child.occurs
        return total
    if item.pic is None:
        return None
    pic = _expand_pic(item.pic)
    parts = _numeric_parts(pic)
    if parts is None:
        return len(pic.replace("V", ""))
    digits, _, signed = parts
    packed = _usage_bytes(item, digits)
    if packed is not None:
        return packed
    return digits + (1 if signed and item.sign_separate else 0)


def _storage_segments(item: Item, start: int, name: str) -> list[Segment] | None:
    """Elementary segments of a group as stored (OCCURS expanded, REDEFINES skipped)."""
    if not item.children:
        w = storage_width(item)
        if w is None:
            return None
        text = None
        # Only a FILLER's VALUE is fixed text: a named item can be MOVEd to.
        if item.value is not None and item.name == "FILLER":
            text = item.value.ljust(w)[:w] if item.value != " " else " " * w
        return [Segment(start, w, name, item.pic, text)]
    out: list[Segment] = []
    pos = start
    for child in item.children:
        if child.redefines:
            continue
        for n in range(child.occurs):
            sub = f"{child.name}({n + 1})" if child.occurs > 1 else child.name
            segs = _storage_segments(child, pos, sub)
            if segs is None:
                return None
            out.extend(segs)
            pos = segs[-1].end if segs else pos
    return out


# --------------------------------------------------------------------------- statements


def _items_by_name(roots: Iterable[Item]) -> dict[str, Item]:
    out: dict[str, Item] = {}

    def walk(item: Item) -> None:
        out.setdefault(item.name, item)
        for child in item.children:
            walk(child)

    for root in roots:
        walk(root)
    return out


def _quoted(tok: str) -> bool:
    return tok.startswith(("'", '"'))


def _operands(tokens: list[str], i: int) -> tuple[list[tuple[str, str | None]], int]:
    """(operand, parenthesised suffix) pairs from ``tokens[i]`` on, and where they stop."""
    out: list[tuple[str, str | None]] = []
    while i < len(tokens):
        tok = tokens[i]
        word = tok.rstrip(".").upper()
        if tok == "." or (not _quoted(tok) and (word in _STOP or word.startswith("END-"))):
            return out, i
        ends = tok.endswith(".") and not _quoted(tok)
        suffix = None
        j = i + 1
        while not ends and j + 1 < len(tokens) and tokens[j].upper() in ("OF", "IN"):
            j += 2  # qualification: NAME OF GROUP
        if not ends and j < len(tokens) and tokens[j] == "(":
            k = tokens.index(")", j) if ")" in tokens[j:] else len(tokens) - 1
            suffix = " ".join(tokens[j + 1 : k])
            j = k + 1
        out.append((tok if _quoted(tok) else word, suffix))
        if ends:
            return out, j
        i = j
    return out, i


def _ref_mod_width(suffix: str) -> int | None:
    m = re.fullmatch(r"\s*\S+\s*:\s*(\d+)\s*", suffix)
    return int(m.group(1)) if m else None


def _display_layout(tokens: list[str], i: int, items: dict[str, Item]) -> Layout:
    segments: list[Segment] = []
    pos = 0
    words: list[str] = []
    complete = True
    operands, stop = _operands(tokens, i + 1)
    for op, suffix in operands:
        words.append(op + (f" ({suffix})" if suffix else ""))
        if op[:1] in "\"'":
            text = op[1:-1]
            segments.append(Segment(pos, len(text), op, None, text))
            pos += len(text)
            continue
        upper = op.upper()
        if upper in _FIGURATIVE:
            text = _FIGURATIVE[upper]
            segments.append(Segment(pos, 1, upper, None, text))
            pos += 1
            continue
        item = items.get(upper)
        if item is None:
            complete = False  # a function, numeric literal or unknown name
            break
        name = upper + (f"({suffix})" if suffix and ":" not in suffix else "")
        if suffix and ":" in suffix:
            w = _ref_mod_width(suffix)
            if w is None:
                complete = False
                break
            segments.append(Segment(pos, w, f"{upper}({suffix})", item.pic))
            pos += w
        elif item.children:
            segs = _storage_segments(item, pos, name)
            if segs is None:
                complete = False
                break
            segments.extend(segs)
            pos = segs[-1].end if segs else pos
        else:
            w = display_width(item)
            if w is None:
                complete = False
                break
            segments.append(Segment(pos, w, name, item.pic))
            pos += w
    if "ADVANCING" in (t.rstrip(".").upper() for t in tokens[stop : stop + 4]):
        complete = False  # the line continues in the next DISPLAY
    return Layout("DISPLAY " + " ".join(words), tuple(segments), complete)


def _write_layout(tokens: list[str], i: int, items: dict[str, Item]) -> Layout | None:
    if i + 1 >= len(tokens):
        return None
    record = tokens[i + 1].rstrip(".").upper()
    source = record
    if i + 3 < len(tokens) and tokens[i + 2].upper() == "FROM":
        source = tokens[i + 3].rstrip(".").upper()
    item = items.get(source)
    if item is None:
        return None
    segs = _storage_segments(item, 0, source)
    if segs is None:
        return None
    return Layout(f"WRITE {record} FROM {source}", tuple(segs), True)


def output_layouts(source: str) -> list[Layout]:
    """A layout for every DISPLAY and WRITE statement in the program."""
    items = _items_by_name(parse_data_division(source).values())
    tokens = _TOKEN.findall(_division(source_text(source), "PROCEDURE"))
    layouts: list[Layout] = []
    for i, tok in enumerate(tokens):
        word = tok.upper()
        layout: Layout | None
        if word == "DISPLAY":
            layout = _display_layout(tokens, i, items)
        elif word == "WRITE":
            layout = _write_layout(tokens, i, items)
        else:
            continue
        if layout is not None and layout.segments:
            layouts.append(layout)
    return layouts


# --------------------------------------------------------------------------- tracing


def fits(layout: Layout, line: str) -> int | None:
    """Literal characters of ``layout`` found at their columns in ``line``; None if it misfits."""
    if layout.complete and len(line) > layout.width:
        return None
    padded = line.ljust(layout.width)
    score = 0
    for seg in layout.segments:
        if seg.literal is None:
            continue
        if padded[seg.start : seg.end] != seg.literal:
            return None
        score += len(seg.literal.strip())
    return score


def _best(layouts: Iterable[Layout], line: str) -> list[Layout]:
    scored = [(s, lay) for lay in layouts if (s := fits(lay, line)) is not None]
    if not scored:
        return []
    top = max(s for s, _ in scored)
    return [lay for s, lay in scored if s == top]


def _unique(found: set[Segment]) -> Segment | None:
    names = {(seg.name, seg.pic, seg.start, seg.width) for seg in found}
    return next(iter(found)) if len(names) == 1 else None


def segment_at(layouts: Iterable[Layout], line: str, column: int) -> Segment | None:
    """The segment that printed ``column`` of ``line`` (an expected, COBOL output line)."""
    found = {
        seg for lay in _best(layouts, line) for seg in lay.segments if seg.start <= column < seg.end
    }
    return _unique(found)


def _is_data(seg: Segment) -> bool:
    return seg.literal is None


def _culprit(segs: tuple[Segment, ...], i: int, column: int) -> Segment:
    """The data item most likely at fault when column ``column`` of segment ``i`` is wrong.

    A literal is rarely printed wrongly itself: if the first wrong column is
    where a literal starts, or in the spaces it starts with, the item before
    it had the wrong width; if it is in a literal of separator spaces with no
    item before, the item after it (whose padding joins them) is the usual
    cause.
    """
    seg = segs[i]
    if _is_data(seg):
        return seg
    lead = (seg.literal or "")[: column - seg.start]
    if not lead.strip() and i > 0 and _is_data(segs[i - 1]):
        return segs[i - 1]
    blank = seg.literal is not None and not seg.literal.strip()
    if blank and i + 1 < len(segs) and _is_data(segs[i + 1]):
        return segs[i + 1]
    return seg


def blame(layouts: Iterable[Layout], line: str, column: int) -> Segment | None:
    """The item to blame for a wrong ``column`` in ``line`` (an expected, COBOL output line).

    Like ``segment_at``, but a column on a literal is attributed to the
    neighbouring data item (see ``_culprit``), and a column past the end of
    the line to the last item: the translation printed it too wide.
    """
    found: set[Segment] = set()
    for lay in _best(layouts, line):
        segs = lay.segments
        i = next((k for k, s in enumerate(segs) if s.start <= column < s.end), None)
        if i is None and column >= lay.width:
            i = len(segs) - 1
        if i is not None:
            found.add(_culprit(segs, i, column))
    return _unique(found)


def first_column(expected: str, actual: str) -> int:
    """0-based column of the first differing character (lines padded with spaces)."""
    width = max(len(expected), len(actual))
    a, b = expected.ljust(width), actual.ljust(width)
    return next((i for i in range(width) if a[i] != b[i]), width)


def pic_class(seg: Segment) -> str:
    """A coarse kind of field, for counting which kinds of PIC go wrong."""
    if seg.literal is not None and seg.pic is None:
        return "literal (wrong message or branch)"
    if seg.pic is None:
        return "group"
    pic = _expand_pic(seg.pic)
    if set(pic) <= set("XA"):
        return "alphanumeric"
    parts = _numeric_parts(pic)
    if parts is not None:
        _, has_v, signed = parts
        return "unedited numeric" + (", signed" if signed else "") + (", decimal" if has_v else "")
    if "CR" in pic or "DB" in pic or set(pic) & set("+-"):
        return "edited, with sign"
    if "$" in pic:
        return "edited, currency"
    return "edited (Z , .)"
