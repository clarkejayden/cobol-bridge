"""Deterministic fixes applied by the harness, not the model (plan step 2).

Each fix rewrites only what it names and never the program's logic. Which
fixes are enabled is part of a run's configuration, and every attempt
records which of them fired, so results with and without them stay separable.

- ``imports``: javac's ``cannot find symbol`` on a known JDK class gets its
  ``import`` line.
- ``prose``: text before the program's first line (``import``/``package``/
  ``class``) or after its last closing brace is removed.
- ``float-hints``: not a code rewrite. A floating-point rejection is sent back
  with the BigDecimal form for each offending line instead of the generic rule.
"""

from __future__ import annotations

import re

IMPORTS = "imports"
PROSE = "prose"
FLOAT_HINTS = "float-hints"
FIXES = (IMPORTS, PROSE, FLOAT_HINTS)

# Simple class names a translation plausibly uses without importing, and their
# packages. Names that exist in more than one JDK package (Date, List in java.awt)
# are mapped to the one a console program means.
KNOWN_CLASSES: dict[str, str] = {
    **dict.fromkeys(["BigDecimal", "BigInteger", "MathContext", "RoundingMode"], "java.math"),
    **dict.fromkeys(
        [
            "BufferedReader",
            "BufferedWriter",
            "File",
            "FileInputStream",
            "FileOutputStream",
            "FileReader",
            "FileWriter",
            "IOException",
            "InputStream",
            "InputStreamReader",
            "OutputStreamWriter",
            "PrintStream",
            "PrintWriter",
            "UncheckedIOException",
        ],
        "java.io",
    ),
    **dict.fromkeys(["Files", "Path", "Paths", "StandardOpenOption"], "java.nio.file"),
    "StandardCharsets": "java.nio.charset",
    **dict.fromkeys(
        [
            "ArrayList",
            "Arrays",
            "Collections",
            "HashMap",
            "HashSet",
            "Iterator",
            "LinkedHashMap",
            "List",
            "Locale",
            "Map",
            "Objects",
            "Optional",
            "Scanner",
            "Set",
            "TreeMap",
        ],
        "java.util",
    ),
    **dict.fromkeys(["Matcher", "Pattern"], "java.util.regex"),
    **dict.fromkeys(["Collectors", "IntStream", "Stream"], "java.util.stream"),
    "DecimalFormat": "java.text",
}

# javac: "Main.java:3: error: cannot find symbol" ... "  symbol:   class BigDecimal"
# (or "variable RoundingMode" for a static use such as RoundingMode.HALF_UP).
_SYMBOL = re.compile(r"^\s*symbol:\s+(?:class|variable)\s+(\w+)\s*$", re.MULTILINE)
_IMPORT = re.compile(r"^\s*import\s+(static\s+)?([\w.]+)(\.\*)?\s*;", re.MULTILINE)
_PACKAGE = re.compile(r"^\s*package\s+[\w.]+\s*;[^\n]*\n", re.MULTILINE)
_START = re.compile(
    r"^[ \t]*(import\s|package\s|(public\s+|final\s+|abstract\s+)*(class|record|interface)\s+\w)",
    re.MULTILINE,
)


def missing_imports(java: str, diagnostics: str) -> list[str]:
    """Imports for the known JDK classes javac could not find, e.g. ``java.math.BigDecimal``."""
    names = {m.group(1) for m in _SYMBOL.finditer(diagnostics)}
    imported = {m.group(2) + (m.group(3) or "") for m in _IMPORT.finditer(java) if not m.group(1)}
    out: list[str] = []
    for name in sorted(names):
        package = KNOWN_CLASSES.get(name)
        if package is None:
            continue
        full = f"{package}.{name}"
        if full not in imported and f"{package}.*" not in imported:
            out.append(full)
    return out


def add_imports(java: str, imports: list[str]) -> str:
    """``java`` with ``import`` lines added after the package line and existing imports."""
    if not imports:
        return java
    block = "".join(f"import {name};\n" for name in imports)
    existing = list(_IMPORT.finditer(java))
    if existing:
        newline = java.find("\n", existing[-1].end())
        end = len(java) if newline < 0 else newline + 1
        return java[:end] + block + java[end:]
    package = _PACKAGE.search(java)
    at = package.end() if package else 0
    return java[:at] + block + java[at:]


def strip_prose(java: str) -> str:
    """``java`` without text before its first program line or after its last ``}``."""
    start = _START.search(java)
    end = java.rfind("}")
    if start is None or end < start.start():
        return java
    return java[start.start() : end + 1] + "\n"


def fix_prose(java: str) -> tuple[str, str | None]:
    """Strip prose around the program; return the code and a note if anything was removed.

    Runs before the floating-point check, since a decimal number in the prose
    would otherwise be rejected as a floating-point literal.
    """
    stripped = strip_prose(java)
    if stripped.strip() == java.strip():
        return java, None
    removed = len(java.strip().splitlines()) - len(stripped.strip().splitlines())
    return stripped, f"{PROSE}: removed {removed} lines outside the program"


def fix_imports(java: str, diagnostics: str) -> tuple[str, str | None]:
    """Add the imports javac's errors call for; return the code and a note if any were added."""
    needed = missing_imports(java, diagnostics)
    if not needed:
        return java, None
    return add_imports(java, needed), f"{IMPORTS}: {', '.join(needed)}"


# Floating-point hints: the BigDecimal form for each kind of violation.
_LITERAL = re.compile(r"(?<![\w.\"])(\d+\.\d+|\.\d+|\d+\.)(?:[dDfF])?(?![\w.])")


def float_hint(line: str) -> str:
    """One line of advice for a line the floating-point check rejected."""
    code = line.split(": ", 2)[-1] if line.startswith("line ") else line
    hints: list[str] = []
    if re.search(r"\b(double|float|Double|Float)\b", code):
        hints.append("declare it as BigDecimal")
    literals = _LITERAL.findall(code)
    if literals:
        shown = ", ".join(f'new BigDecimal("{lit.rstrip(".")}")' for lit in dict.fromkeys(literals))
        hints.append(f"write the constant as {shown}")
    if "Math.pow" in code:
        hints.append("use x.pow(n) for an integer power, or repeated multiply()")
    if re.search(r"Math\.(round|floor|ceil|rint)\b", code):
        hints.append("use x.setScale(0, RoundingMode.HALF_UP) or RoundingMode.DOWN")
    if re.search(r"Math\.(sqrt|exp|log|log10)\b", code):
        hints.append("use x.sqrt(new MathContext(20)) or avoid the function")
    if "Math.random" in code:
        hints.append("COBOL has no random numbers here; remove it")
    if ".doubleValue(" in code or ".floatValue(" in code:
        hints.append("keep the value as BigDecimal; do not convert it")
    return "; ".join(hints) or "replace the floating-point value with BigDecimal"
