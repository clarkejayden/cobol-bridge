"""Every corpus program must compile under GnuCOBOL and run cleanly on its generated inputs."""

from pathlib import Path

import pytest

from cobol_bridge.inputs.generator import generate_cases
from cobol_bridge.inputs.programio import expand_copybooks, program_io
from cobol_bridge.pipeline.verify import cobol_baseline
from cobol_bridge.sandbox.programs import compile_cobol
from cobol_bridge.sandbox.runner import workspace
from cobol_bridge.sandbox.toolchain import Toolchain

CORPUS = Path(__file__).resolve().parents[1] / "corpus"
PROGRAMS = sorted(CORPUS.glob("*.cbl"))


def test_corpus_has_ten_programs() -> None:
    assert len(PROGRAMS) >= 10


@pytest.mark.toolchain
@pytest.mark.parametrize("path", PROGRAMS, ids=lambda p: p.stem)
def test_program_compiles_and_runs(path: Path, toolchain: Toolchain) -> None:
    source = path.read_text()
    with workspace(toolchain.search_path()) as ws:
        outcome = compile_cobol(ws, toolchain, source)
        assert outcome.program is not None, outcome.diagnostics
        for case in generate_cases(source, seed=42, program=path.stem):
            res = outcome.program.run(case.stdin)
            assert res.ok, f"{case.name}: rc={res.returncode} {res.stderr!r}"
            assert res.stdout.strip(), f"{case.name}: no output"


BATCH = sorted((CORPUS / "batch").glob("*.cbl"))


def test_batch_corpus() -> None:
    assert {p.stem for p in BATCH} == {"HEADCNT", "PAYRUN", "SALESRPT", "TXNSPLIT"}


@pytest.mark.toolchain
@pytest.mark.parametrize("path", BATCH, ids=lambda p: p.stem)
def test_batch_program_runs_on_every_case(path: Path, toolchain: Toolchain) -> None:
    """Every generated file case runs cleanly and writes every declared output file."""
    expanded = expand_copybooks(path.read_text(), [path.parent / "copybooks"])
    io = program_io(expanded.source)
    outputs = tuple(s.assign for s in io.outputs)
    cases = generate_cases(expanded.source, seed=42, program=path.stem.upper(), io=io)
    baseline = cobol_baseline(expanded.source, cases, toolchain, outputs)
    assert not baseline.dropped
    for name, out in baseline.outputs.items():
        assert b"(not created)" not in out, name
        assert all(f"=== {f} ===".encode() in out for f in outputs), name
    # Files with data make it into the outputs (not only the empty-file case).
    assert len(set(baseline.outputs.values())) > len(cases) // 2


PROBES = sorted((CORPUS / "probes").glob("*.cbl"))
HOLDOUT = sorted((CORPUS / "holdout").glob("*.cbl"))


def test_probe_and_holdout_corpora() -> None:
    assert len(PROBES) == 16
    assert {p.stem for p in HOLDOUT} == {"INVOICE", "SHIPPING"}


@pytest.mark.toolchain
@pytest.mark.parametrize("path", PROBES + HOLDOUT, ids=lambda p: p.stem)
def test_probe_runs_on_every_case(path: Path, toolchain: Toolchain) -> None:
    """Every case runs cleanly, and the cases are not all alike."""
    source = path.read_text()
    io = program_io(source)
    outputs = tuple(s.assign for s in io.outputs)
    cases = generate_cases(source, seed=42, program=path.stem, io=io)
    baseline = cobol_baseline(source, cases, toolchain, outputs)
    assert not baseline.dropped
    assert len(set(baseline.outputs.values())) >= 6
