"""Command-line interface: ``cobol-bridge translate | eval | report``."""

from __future__ import annotations

import re
import subprocess
from datetime import UTC, datetime
from pathlib import Path
from typing import Annotated, Any

import typer

from cobol_bridge.llm.base import GenerationParams, LLMError
from cobol_bridge.llm.ollama import OllamaProvider
from cobol_bridge.llm.prompts import PROMPT_VARIANTS
from cobol_bridge.pipeline.fixes import FIXES, IMPORTS, PROSE
from cobol_bridge.pipeline.focused import FEEDBACK, FULL
from cobol_bridge.pipeline.loop import (
    REPAIR_STRATEGIES,
    PipelineConfig,
    RunRecord,
    translate_program,
)
from cobol_bridge.report.diagnose import (
    AttemptDiagnosis,
    Program,
    diagnose_record,
    load_program,
    render,
)
from cobol_bridge.report.failures import failures, render_table
from cobol_bridge.report.fixcheck import FixOutcome, check_record
from cobol_bridge.report.fixcheck import render as render_fixcheck
from cobol_bridge.report.render import (
    corpus_of,
    feedback_of,
    fixes_of,
    render_html,
    render_markdown,
    select_runs,
)
from cobol_bridge.report.replicates import (
    group_replicates,
    render_program_grid,
    render_replicates,
)
from cobol_bridge.report.store import append_record, read_records
from cobol_bridge.sandbox.toolchain import ToolchainError, find_toolchain, tool_versions

app = typer.Typer(
    help="Translate COBOL to Java with a local LLM and prove it with differential tests.",
    no_args_is_help=True,
    add_completion=False,
)

DEFAULT_MODEL = "granite4:micro"
DEFAULT_RESULTS = Path("results/results.jsonl")

ModelOpt = Annotated[str, typer.Option("--model", "-m", help="Any model pulled into Ollama.")]
AttemptsOpt = Annotated[int, typer.Option(help="Translate + repair attempts per program.")]
SeedOpt = Annotated[int, typer.Option(help="Sampling seed passed to the model.")]
TempOpt = Annotated[float, typer.Option(help="Sampling temperature.")]
CtxOpt = Annotated[int, typer.Option(help="Model context window (tokens).")]
InputSeedOpt = Annotated[int, typer.Option(help="Seed for random test inputs.")]
RandomOpt = Annotated[int, typer.Option(help="Random test cases per program.")]
ResultsOpt = Annotated[Path, typer.Option(help="JSONL file results are appended to.")]
RepairOpt = Annotated[
    str,
    typer.Option(
        help="fresh: new prompt quoting the failing code, sampled at --repair-temperature; "
        "replay: replay the answer as the model's own turn (Phase 1 behaviour); "
        "sample: no repair, each attempt answers the original request afresh and the "
        "best attempt is kept."
    ),
]
RepairTempOpt = Annotated[float, typer.Option(help="Temperature for repair attempts (fresh).")]
FixOpt = Annotated[
    list[str] | None,
    typer.Option(
        "--fix",
        help="Harness fix to enable (repeatable): imports, prose, float-hints.",
    ),
]
FeedbackOpt = Annotated[
    str,
    typer.Option(
        help="How wrong output is reported in repairs: full (first case's diff) or focused "
        "(the most common problem, its line, columns and COBOL field)."
    ),
]
VariantOpt = Annotated[
    str,
    typer.Option(
        help="base: rules only; examples: + worked DISPLAY examples; helpers: + the Pic class."
    ),
]


def _echo(msg: str) -> None:
    typer.echo(msg, err=True)


def _run_id(
    model: str, variant: str = "base", fixes: tuple[str, ...] = (), feedback: str = FULL
) -> str:
    stamp = datetime.now(UTC).strftime("%Y%m%dT%H%M%SZ")
    suffix = "" if variant == "base" else f"-{variant}"
    if fixes:
        suffix += "-fix-" + "-".join(fixes)
    if feedback != FULL:
        suffix += f"-fb-{feedback}"
    return f"{stamp}-{re.sub(r'[^A-Za-z0-9.]+', '-', model)}{suffix}"


def _git_commit() -> str:
    try:
        out = subprocess.run(
            ["git", "rev-parse", "--short", "HEAD"],
            capture_output=True,
            text=True,
            timeout=5,
            check=False,
        )
        return out.stdout.strip()
    except OSError:
        return ""


def _setup(model: str) -> tuple[OllamaProvider, Any, dict[str, str]]:
    try:
        tc = find_toolchain()
    except ToolchainError as exc:
        _echo(f"error: {exc}")
        raise typer.Exit(2) from exc
    provider = OllamaProvider(model)
    try:
        provider.check_ready()
    except LLMError as exc:
        _echo(f"error: {exc}")
        raise typer.Exit(2) from exc
    return provider, tc, tool_versions(tc)


def _config(
    attempts: int,
    seed: int,
    temperature: float,
    num_ctx: int,
    input_seed: int,
    n_random: int,
    artifacts: Path,
    repair_strategy: str,
    repair_temperature: float,
    prompt_variant: str,
    fixes: tuple[str, ...] = (),
    feedback: str = FULL,
) -> PipelineConfig:
    if feedback not in FEEDBACK:
        _echo(f"error: --feedback must be one of {', '.join(FEEDBACK)}")
        raise typer.Exit(2)
    unknown = [f for f in fixes if f not in FIXES]
    if unknown:
        _echo(f"error: unknown --fix {', '.join(unknown)}; choose from {', '.join(FIXES)}")
        raise typer.Exit(2)
    if repair_strategy not in REPAIR_STRATEGIES:
        _echo(f"error: --repair-strategy must be one of {', '.join(REPAIR_STRATEGIES)}")
        raise typer.Exit(2)
    if prompt_variant not in PROMPT_VARIANTS:
        _echo(f"error: --prompt-variant must be one of {', '.join(PROMPT_VARIANTS)}")
        raise typer.Exit(2)
    return PipelineConfig(
        prompt_variant=prompt_variant,
        repair_strategy=repair_strategy,
        repair_temperature=repair_temperature,
        max_attempts=attempts,
        input_seed=input_seed,
        n_random=n_random,
        params=GenerationParams(temperature=temperature, seed=seed, num_ctx=num_ctx),
        artifacts_dir=artifacts,
        fixes=fixes,
        feedback=feedback,
    )


def _corpus_name(directory: Path) -> str:
    """The corpus directory relative to the working directory (e.g. corpus/batch)."""
    resolved = directory.resolve()
    try:
        return resolved.relative_to(Path.cwd().resolve()).as_posix()
    except ValueError:
        return resolved.as_posix()


def _save(rec: RunRecord, results: Path, versions: dict[str, str], commit: str) -> None:
    data = rec.to_json()
    data["toolchain"] = versions
    data["git_commit"] = commit
    append_record(results, data)


@app.command()
def translate(
    program: Annotated[Path, typer.Argument(exists=True, dir_okay=False, help="A .cbl file.")],
    model: ModelOpt = DEFAULT_MODEL,
    max_attempts: AttemptsOpt = 3,
    seed: SeedOpt = 42,
    temperature: TempOpt = 0.0,
    num_ctx: CtxOpt = 8192,
    input_seed: InputSeedOpt = 42,
    n_random: RandomOpt = 20,
    repair_strategy: RepairOpt = "fresh",
    repair_temperature: RepairTempOpt = 0.4,
    prompt_variant: VariantOpt = "base",
    fix: FixOpt = None,
    feedback: FeedbackOpt = FULL,
    results: ResultsOpt = DEFAULT_RESULTS,
) -> None:
    """Explain, translate, verify and repair one COBOL program."""
    provider, tc, versions = _setup(model)
    fixes = tuple(sorted(set(fix or [])))
    run_id = _run_id(model, prompt_variant, fixes, feedback)
    artifacts = results.parent / "artifacts" / run_id
    cfg = _config(
        max_attempts,
        seed,
        temperature,
        num_ctx,
        input_seed,
        n_random,
        artifacts,
        repair_strategy,
        repair_temperature,
        prompt_variant,
        fixes,
        feedback,
    )
    rec = translate_program(program, provider, tc, cfg, run_id=run_id, log=_echo)
    rec.corpus = _corpus_name(program.parent)
    _save(rec, results, versions, _git_commit())
    status = "PASS" if rec.passed else "FAIL"
    typer.echo(
        f"{status} {rec.program}: {rec.tests_passed}/{rec.tests_total} cases, "
        f"{rec.attempts} attempt(s), {rec.wall_s:.0f}s"
    )
    typer.echo(f"artifacts: {artifacts / rec.program}")
    raise typer.Exit(0 if rec.passed else 1)


@app.command("eval")
def evaluate(
    corpus_dir: Annotated[Path, typer.Argument(exists=True, file_okay=False)],
    model: ModelOpt = DEFAULT_MODEL,
    max_attempts: AttemptsOpt = 3,
    seed: SeedOpt = 42,
    temperature: TempOpt = 0.0,
    num_ctx: CtxOpt = 8192,
    input_seed: InputSeedOpt = 42,
    n_random: RandomOpt = 20,
    repair_strategy: RepairOpt = "fresh",
    repair_temperature: RepairTempOpt = 0.4,
    prompt_variant: VariantOpt = "base",
    fix: FixOpt = None,
    feedback: FeedbackOpt = FULL,
    results: ResultsOpt = DEFAULT_RESULTS,
) -> None:
    """Run the full loop on every .cbl program in a directory."""
    programs = sorted(corpus_dir.glob("*.cbl"))
    if not programs:
        _echo(f"error: no .cbl files in {corpus_dir}")
        raise typer.Exit(2)
    provider, tc, versions = _setup(model)
    fixes = tuple(sorted(set(fix or [])))
    run_id = _run_id(model, prompt_variant, fixes, feedback)
    commit = _git_commit()
    cfg = _config(
        max_attempts,
        seed,
        temperature,
        num_ctx,
        input_seed,
        n_random,
        results.parent / "artifacts" / run_id,
        repair_strategy,
        repair_temperature,
        prompt_variant,
        fixes,
        feedback,
    )
    _echo(f"run {run_id}: {len(programs)} programs, model {model}")
    records: list[dict[str, Any]] = []
    for path in programs:
        try:
            rec = translate_program(path, provider, tc, cfg, run_id=run_id, log=_echo)
        except LLMError as exc:
            _echo(f"{path.stem}: LLM error: {exc}")
            raise typer.Exit(2) from exc
        rec.corpus = _corpus_name(corpus_dir)
        _save(rec, results, versions, commit)
        records.append(rec.to_json())
    typer.echo(summary_table(records))
    if provider.retries:
        typer.echo(f"\nOllama requests retried after a transient error: {provider.retries}")
    typer.echo(f"\nrun id: {run_id}  results: {results}")


@app.command()
def report(
    results: ResultsOpt = DEFAULT_RESULTS,
    run_id: Annotated[
        list[str] | None, typer.Option(help="Report these runs (repeatable) instead of latest.")
    ] = None,
    out_dir: Annotated[
        Path | None, typer.Option(help="Where report.md and report.html go (default: results/).")
    ] = None,
) -> None:
    """Write Markdown and HTML comparison tables (latest run per model and configuration)."""
    records = list(read_records(results))
    if not records:
        _echo(f"no results in {results}")
        raise typer.Exit(1)
    target = out_dir or results.parent
    target.mkdir(parents=True, exist_ok=True)
    corpora = sorted({corpus_of(r) for r in records}, key=lambda c: (c != "corpus", c))
    wrote = 0
    for corpus in corpora:
        subset = [r for r in records if corpus_of(r) == corpus]
        runs = select_runs(subset, run_id, artifacts=results.parent / "artifacts")
        if not runs:
            continue
        # report.md for the main corpus, report-batch.md for corpus/batch, ...
        stem = "report" if corpus == "corpus" else "report-" + corpus.split("/")[-1]
        markdown = render_markdown(runs, corpus)
        replicates = group_replicates(subset, artifacts=results.parent / "artifacts")
        if replicates:
            markdown += "\n" + render_replicates(replicates, corpus)
            markdown += "\n" + render_program_grid(replicates, corpus)
        (target / f"{stem}.md").write_text(markdown, encoding="utf-8")
        (target / f"{stem}.html").write_text(render_html(runs, corpus), encoding="utf-8")
        typer.echo(markdown)
        _echo(f"wrote {target / stem}.md and {target / stem}.html")
        wrote += 1
    if not wrote:
        _echo("no matching runs")
        raise typer.Exit(1)


@app.command("failures")
def failure_report(
    results: ResultsOpt = DEFAULT_RESULTS,
    corpus: Annotated[str, typer.Option(help="Which corpus: corpus or corpus/batch.")] = "corpus",
    final_only: Annotated[
        bool, typer.Option(help="Count only each program's last attempt.")
    ] = False,
) -> None:
    """Tally failed attempts by category (latest run per model and configuration)."""
    records = [r for r in read_records(results) if corpus_of(r) == corpus]
    artifacts = results.parent / "artifacts"
    runs = select_runs(records, artifacts=artifacts)
    if not runs:
        _echo(f"no runs for {corpus}")
        raise typer.Exit(1)
    columns = [(f"`{s.model}`<br>{s.config}", failures(s.records, artifacts)) for s in runs]
    typer.echo(render_table(columns, final_only=final_only))


@app.command()
def diagnose(
    results: ResultsOpt = DEFAULT_RESULTS,
    corpus: Annotated[str, typer.Option(help="Which corpus: corpus or corpus/batch.")] = "corpus",
    variant: Annotated[str, typer.Option(help="Prompt variant to include.")] = "base",
    strategy: Annotated[str, typer.Option(help="Repair strategy to include.")] = "fresh",
    fix: Annotated[
        list[str] | None,
        typer.Option("--fix", help="Only runs with exactly these harness fixes (repeatable)."),
    ] = None,
    feedback: Annotated[str, typer.Option(help="Repair feedback to include.")] = FULL,
    run_id: Annotated[
        list[str] | None, typer.Option(help="Only these runs (repeatable); default: all.")
    ] = None,
    out: Annotated[Path | None, typer.Option(help="Markdown output file.")] = None,
) -> None:
    """Re-run every saved attempt and tag all of its errors (cached in diagnosis.jsonl)."""
    wanted = "+".join(sorted(set(fix or [])))
    try:
        tc = find_toolchain()
    except ToolchainError as exc:
        _echo(f"error: {exc}")
        raise typer.Exit(2) from exc
    records = [
        r
        for r in read_records(results)
        if corpus_of(r) == corpus
        and (r.get("prompt_variant") or "base") == variant
        and r.get("repair_strategy", "replay") == strategy
        and fixes_of(r) == wanted
        and feedback_of(r) == feedback
        and (not run_id or r["run_id"] in run_id)
    ]
    if not records:
        _echo("no matching runs")
        raise typer.Exit(1)
    cache_path = results.parent / "diagnosis.jsonl"
    cached = {
        (d.run_id, d.program, d.attempt): d
        for d in map(AttemptDiagnosis.from_json, read_records(cache_path))
    }
    programs: dict[tuple[str, str], Program] = {}
    diagnoses: list[AttemptDiagnosis] = []
    for r in records:
        keys = [(r["run_id"], r["program"], a["attempt"]) for a in r["attempt_log"]]
        if all(k in cached for k in keys):
            diagnoses.extend(cached[k] for k in keys)
            continue
        pkey = (r["program"], str(r["input_seed"]))
        if pkey not in programs:
            programs[pkey] = load_program(Path.cwd(), r, tc)
        fresh = diagnose_record(r, programs[pkey], results.parent / "artifacts", tc)
        for d in fresh:
            append_record(cache_path, d.to_json())
        diagnoses.extend(fresh)
        _echo(f"{r['run_id']} {r['program']}: {len(fresh)} attempts re-run")
    runs = len({r["run_id"] for r in records})
    config = f"{variant} prompt" + (f", fixes: {wanted.replace('+', ', ')}" if wanted else "")
    config += f", {feedback} feedback" if feedback != FULL else ""
    config += f", {strategy} strategy" if strategy != "fresh" else ""
    title = f"Every error: {corpus}, {config}, {runs} runs"
    markdown = render(diagnoses, title)
    name = (
        f"{corpus.split('/')[-1]}-{variant}"
        + (f"-fix-{wanted.replace('+', '-')}" if wanted else "")
        + (f"-fb-{feedback}" if feedback != FULL else "")
        + (f"-{strategy}" if strategy != "fresh" else "")
    )
    target = out or results.parent / f"diagnosis-{name}.md"
    target.write_text(markdown, encoding="utf-8")
    typer.echo(markdown)
    _echo(f"wrote {target}")


@app.command()
def fixcheck(
    results: ResultsOpt = DEFAULT_RESULTS,
    corpus: Annotated[str, typer.Option(help="Which corpus: corpus or corpus/batch.")] = "corpus",
    fix: Annotated[
        list[str] | None, typer.Option("--fix", help="Code fix to apply (repeatable).")
    ] = None,
    run_id: Annotated[
        list[str] | None, typer.Option(help="Only these runs (repeatable); default: all.")
    ] = None,
    out: Annotated[Path | None, typer.Option(help="Markdown output file.")] = None,
) -> None:
    """Apply harness fixes to saved attempts of runs made without them, and re-verify."""
    fixes = tuple(sorted(set(fix or [IMPORTS, PROSE])))
    try:
        tc = find_toolchain()
    except ToolchainError as exc:
        _echo(f"error: {exc}")
        raise typer.Exit(2) from exc
    records = [
        r
        for r in read_records(results)
        if corpus_of(r) == corpus and not fixes_of(r) and (not run_id or r["run_id"] in run_id)
    ]
    if not records:
        _echo("no matching runs")
        raise typer.Exit(1)
    programs: dict[tuple[str, str], Program] = {}
    outcomes: list[FixOutcome] = []
    for r in records:
        if not any(a["stage"] in ("static_check", "compile") for a in r["attempt_log"]):
            continue
        pkey = (r["program"], str(r["input_seed"]))
        if pkey not in programs:
            programs[pkey] = load_program(Path.cwd(), r, tc)
        found = check_record(r, programs[pkey], results.parent / "artifacts", tc, fixes)
        outcomes.extend(found)
        _echo(f"{r['run_id']} {r['program']}: {len(found)} attempts changed")
    runs = len({r["run_id"] for r in records})
    title = f"Harness fixes ({', '.join(fixes)}) on saved attempts: {corpus}, {runs} runs"
    markdown = render_fixcheck(outcomes, records, title)
    target = out or results.parent / f"fixcheck-{corpus.split('/')[-1]}.md"
    target.write_text(markdown, encoding="utf-8")
    typer.echo(markdown)
    _echo(f"wrote {target}")


def summary_table(records: list[dict[str, Any]]) -> str:
    """Per-program rows plus aggregate metrics, as plain text."""
    lines = [
        f"{'program':<10} {'result':<6} {'attempts':>8} {'cases':>9} {'stage':<12} "
        f"{'tokens':>7} {'llm s':>7}"
    ]
    for r in records:
        lines.append(
            f"{r['program']:<10} {'PASS' if r['passed'] else 'FAIL':<6} {r['attempts']:>8} "
            f"{r['tests_passed']:>4}/{r['tests_total']:<4} {r['final_stage']:<12} "
            f"{r['prompt_tokens'] + r['completion_tokens']:>7} {r['llm_latency_s']:>7.0f}"
        )
    n = len(records)
    if n:
        first = sum(r["passed_first_try"] for r in records)
        passed = sum(r["passed"] for r in records)
        compiled = sum(r["compile_ok"] for r in records)
        avg_attempts = sum(r["attempts"] for r in records) / n
        cases = sum(r["tests_passed"] for r in records), sum(r["tests_total"] for r in records)
        lines += [
            "",
            f"model                     {records[0]['model']}",
            f"pass rate, first try      {first}/{n} ({100 * first / n:.0f}%)",
            f"pass rate, after repair   {passed}/{n} ({100 * passed / n:.0f}%)",
            f"compiled (final attempt)  {compiled}/{n}",
            f"test cases passed         {cases[0]}/{cases[1]}",
            f"avg attempts              {avg_attempts:.2f}",
            f"avg LLM time / program    {sum(r['llm_latency_s'] for r in records) / n:.0f}s",
        ]
    return "\n".join(lines)
