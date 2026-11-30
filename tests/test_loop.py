"""The translate -> verify -> repair loop, driven by a scripted fake provider (no Ollama)."""

from __future__ import annotations

from pathlib import Path

import pytest

from cobol_bridge.llm.base import GenerationAborted
from cobol_bridge.llm.fake import FakeProvider
from cobol_bridge.pipeline.loop import PipelineConfig, RunRecord, translate_program
from cobol_bridge.sandbox.toolchain import Toolchain

ROOT = Path(__file__).resolve().parents[1]
PROGRAM = ROOT / "corpus" / "SALESTAX.cbl"
FIXTURES = ROOT / "tests" / "fixtures"

pytestmark = pytest.mark.toolchain


def java(name: str) -> str:
    return (
        "Here is the translation:\n```java\n"
        + (FIXTURES / f"salestax_{name}.java").read_text()
        + "```\n"
    )


def run(
    replies: list[str],
    toolchain: Toolchain,
    tmp_path: Path,
    attempts: int = 3,
    strategy: str = "fresh",
) -> tuple[RunRecord, FakeProvider]:
    provider = FakeProvider(["It computes sales tax.", *replies])
    cfg = PipelineConfig(max_attempts=attempts, artifacts_dir=tmp_path, repair_strategy=strategy)
    rec = translate_program(PROGRAM, provider, toolchain, cfg, run_id="test")
    return rec, provider


def test_correct_translation_passes_first_try(toolchain: Toolchain, tmp_path: Path) -> None:
    rec, provider = run([java("correct")], toolchain, tmp_path)
    assert rec.passed and rec.passed_first_try
    assert rec.attempts == 1
    assert rec.tests_passed == rec.tests_total > 10
    assert len(provider.calls) == 2  # explain + translate
    assert (tmp_path / "SALESTAX" / "Main.java").exists()
    assert (tmp_path / "SALESTAX" / "explanation.md").read_text() == "It computes sales tax."


def test_prompt_variant_reaches_prompt_and_record(toolchain: Toolchain, tmp_path: Path) -> None:
    provider = FakeProvider(["It computes sales tax.", java("correct")])
    cfg = PipelineConfig(artifacts_dir=tmp_path, prompt_variant="examples")
    rec = translate_program(PROGRAM, provider, toolchain, cfg, run_id="test")
    assert rec.passed and rec.prompt_variant == "examples"
    assert "Worked DISPLAY examples" in provider.calls[1][-1].content


def test_helpers_variant_compiles_pic_with_translation(
    toolchain: Toolchain, tmp_path: Path
) -> None:
    provider = FakeProvider(["It computes sales tax.", java("pic")])
    cfg = PipelineConfig(artifacts_dir=tmp_path, prompt_variant="helpers")
    rec = translate_program(PROGRAM, provider, toolchain, cfg, run_id="test")
    assert rec.passed and rec.passed_first_try, rec.attempt_log
    assert "class `Pic` is compiled together" in provider.calls[1][-1].content


def test_pic_translation_fails_without_helper(toolchain: Toolchain, tmp_path: Path) -> None:
    rec, _ = run([java("pic")], toolchain, tmp_path, attempts=1)
    assert rec.final_stage == "compile"  # Pic is only provided by the helpers variant


def test_aborted_generation_is_a_failed_attempt(toolchain: Toolchain, tmp_path: Path) -> None:
    abort = GenerationAborted("prediction aborted, token repeat limit reached")
    provider = FakeProvider(["It computes sales tax.", abort, java("correct")])
    cfg = PipelineConfig(artifacts_dir=tmp_path)
    rec = translate_program(PROGRAM, provider, toolchain, cfg, run_id="test")
    assert rec.passed and rec.attempts == 2
    first = rec.attempt_log[0]
    assert first.stage == "no_code" and first.failure.startswith("generation aborted")
    repair = provider.calls[2][-1].content
    assert "cut off by the model server" in repair and "```java\n\n```" not in repair


def test_repairs_compile_error_then_wrong_output(toolchain: Toolchain, tmp_path: Path) -> None:
    rec, provider = run(
        [java("compile_error"), java("wrong_output"), java("correct")], toolchain, tmp_path
    )
    assert rec.passed and not rec.passed_first_try
    assert [a.stage for a in rec.attempt_log] == ["compile", "run", "passed"]
    assert rec.attempt_log[1].tests_passed < rec.attempt_log[1].tests_total

    compile_feedback = provider.calls[2][-1].content
    assert "does not compile" in compile_feedback
    assert "';' expected" in compile_feedback

    mismatch_feedback = provider.calls[3][-1].content
    assert "differs from COBOL" in mismatch_feedback
    assert "-TAX" in mismatch_feedback and "+TAX" in mismatch_feedback
    # a fresh repair conversation: system + one user turn quoting the failing code
    assert [m.role for m in provider.calls[3]] == ["system", "user"]
    assert "RoundingMode.DOWN" in mismatch_feedback  # the wrong-output code is quoted
    assert "Translate this COBOL program" in mismatch_feedback
    assert rec.repeated_repairs == 0


def test_repairs_sample_differently(toolchain: Toolchain, tmp_path: Path) -> None:
    rec, provider = run(
        [java("compile_error"), java("compile_error"), java("correct")], toolchain, tmp_path
    )
    temps = [p.temperature for p in provider.params]
    seeds = [p.seed for p in provider.params]
    assert temps == [0.0, 0.0, 0.4, 0.4]  # explain, attempt 1, repairs
    assert seeds == [42, 42, 43, 44]
    assert [a.repeated_code for a in rec.attempt_log] == [False, True, False]
    assert rec.repeated_repairs == 1
    assert rec.repair_strategy == "fresh"


def test_replay_strategy_reproduces_phase1(toolchain: Toolchain, tmp_path: Path) -> None:
    rec, provider = run(
        [java("wrong_output"), java("correct")], toolchain, tmp_path, strategy="replay"
    )
    assert rec.passed
    assert [m.role for m in provider.calls[2]] == ["system", "user", "assistant", "user"]
    assert {p.temperature for p in provider.params} == {0.0}


def test_gives_up_after_max_attempts(toolchain: Toolchain, tmp_path: Path) -> None:
    rec, _ = run([java("wrong_output")] * 2, toolchain, tmp_path, attempts=2)
    assert not rec.passed
    assert rec.attempts == 2
    assert rec.final_stage == "run"
    assert rec.compile_ok
    assert 0 < rec.tests_passed < rec.tests_total


def test_floating_point_translation_rejected_before_compile(
    toolchain: Toolchain, tmp_path: Path
) -> None:
    floaty = java("correct").replace('new BigDecimal("7.25")', "BigDecimal.valueOf(7.25)")
    rec, provider = run([floaty, java("correct")], toolchain, tmp_path)
    assert [a.stage for a in rec.attempt_log] == ["static_check", "passed"]
    assert "BigDecimal" in provider.calls[2][-1].content


def test_answer_without_code_is_retried(toolchain: Toolchain, tmp_path: Path) -> None:
    rec, _ = run(["Sorry, I can't.", java("correct")], toolchain, tmp_path)
    assert [a.stage for a in rec.attempt_log] == ["no_code", "passed"]


def test_record_is_serialisable(toolchain: Toolchain, tmp_path: Path) -> None:
    import json

    rec, _ = run([java("correct")], toolchain, tmp_path)
    data = json.loads(json.dumps(rec.to_json()))
    for key in (
        "model",
        "attempts",
        "compile_ok",
        "tests_passed",
        "tests_total",
        "prompt_tokens",
        "completion_tokens",
        "llm_latency_s",
        "seed",
        "temperature",
    ):
        assert key in data


TXNSPLIT = ROOT / "corpus" / "batch" / "TXNSPLIT.cbl"


def test_file_program_end_to_end(toolchain: Toolchain, tmp_path: Path) -> None:
    """A correct file-based translation passes; the prompt carries copybook and file rules."""
    good = "```java\n" + (FIXTURES / "txnsplit_pic.java").read_text() + "```\n"
    provider = FakeProvider(["It validates transactions.", good])
    cfg = PipelineConfig(artifacts_dir=tmp_path, prompt_variant="helpers")
    rec = translate_program(TXNSPLIT, provider, toolchain, cfg, run_id="test")
    assert rec.passed and rec.tests_total > 20, rec.attempt_log
    prompt = provider.calls[1][-1].content
    assert "Copybook TXNREC (included by COPY TXNREC)" in prompt
    assert "Input file TXNFILE (SELECT TXN-FILE, record TXN-REC)" in prompt
    assert "Output file BADFILE" in prompt and "2. Files:" in prompt


def test_missing_output_file_is_reported(toolchain: Toolchain, tmp_path: Path) -> None:
    code = (
        (FIXTURES / "txnsplit_pic.java").read_text().replace('Path.of("BADFILE")', 'Path.of("x")')
    )
    provider = FakeProvider(["It validates transactions.", f"```java\n{code}```\n"])
    cfg = PipelineConfig(artifacts_dir=tmp_path, prompt_variant="helpers", max_attempts=1)
    rec = translate_program(TXNSPLIT, provider, toolchain, cfg, run_id="test")
    assert not rec.passed and rec.final_stage == "run"
    feedback = (tmp_path / "TXNSPLIT" / "attempt-1.feedback.txt").read_text()
    assert "+=== BADFILE (not created) ===" in feedback
    assert "file TXNFILE (" in feedback and "output file NAME" in feedback


def test_sample_strategy_never_sends_feedback(toolchain: Toolchain, tmp_path: Path) -> None:
    rec, provider = run(
        [java("wrong_output"), java("compile_error"), java("compile_error")],
        toolchain,
        tmp_path,
        strategy="sample",
    )
    # Every attempt is the original request, at the same settings as fresh repairs.
    first = provider.calls[1]
    assert all(call == first for call in provider.calls[2:])
    assert [p.temperature for p in provider.params] == [0.0, 0.0, 0.4, 0.4]
    assert [p.seed for p in provider.params] == [42, 42, 43, 44]
    # The best attempt is the result, not the last; feedback is still saved for diagnosis.
    assert rec.attempts == 3 and rec.kept_attempt == 1
    assert rec.final_stage == "run" and rec.compile_ok
    assert 0 < rec.tests_passed == rec.attempt_log[0].tests_passed
    assert (tmp_path / "SALESTAX" / "attempt-1.feedback.txt").exists()
    assert rec.repair_strategy == "sample" and rec.repair_temperature == 0.4


def test_sample_strategy_stops_on_a_pass(toolchain: Toolchain, tmp_path: Path) -> None:
    rec, _ = run([java("compile_error"), java("correct")], toolchain, tmp_path, strategy="sample")
    assert rec.passed and rec.attempts == 2 and rec.kept_attempt == 2


def test_repair_result_is_the_last_attempt(toolchain: Toolchain, tmp_path: Path) -> None:
    rec, _ = run([java("wrong_output"), java("compile_error")], toolchain, tmp_path, attempts=2)
    assert rec.kept_attempt == 2 and rec.final_stage == "compile"


def test_missing_main_class_is_recompiled_and_rerun(
    toolchain: Toolchain, tmp_path: Path, monkeypatch: pytest.MonkeyPatch
) -> None:
    """Step 2 recorded a LOAN attempt as `Could not find or load main class Main` on every
    case, which a re-run did not reproduce. Simulate it by deleting the compiled classes
    before the first Java case: the harness recompiles, re-runs and records it."""
    import shutil

    from cobol_bridge.pipeline import verify

    real = verify.run_case
    deleted: list[bool] = []

    def flaky(program, case, output_files):  # type: ignore[no-untyped-def]
        classes = program.ws.root / "classes"
        if classes.exists() and not deleted:
            shutil.rmtree(classes)
            deleted.append(True)
        return real(program, case, output_files)

    monkeypatch.setattr(verify, "run_case", flaky)
    rec, _ = run([java("correct")], toolchain, tmp_path, attempts=1)
    assert deleted and rec.passed
    reruns = rec.attempt_log[0].harness_reruns
    assert len(reruns) == 1 and reruns[0].endswith("recompiled and re-ran: ran")


def test_missing_main_class_from_the_model_is_retried_once(
    toolchain: Toolchain, tmp_path: Path
) -> None:
    packaged = java("correct").replace("```java\n", "```java\npackage tax;\n", 1)
    rec, _ = run([packaged], toolchain, tmp_path, attempts=1)
    a = rec.attempt_log[0]
    assert a.stage == "run" and a.tests_passed == 0
    assert a.harness_reruns == [a.harness_reruns[0]]
    assert a.harness_reruns[0].endswith("not found again")
