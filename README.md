# cobol-bridge

**An LLM translates COBOL to Java; differential testing against the real COBOL compiler proves whether each translation is correct.**

Runs entirely on a laptop: GnuCOBOL and a JDK compile both sides, and IBM's open
Granite models run locally through Ollama. No API keys and no cloud.

<!-- TODO: replace with a GIF of `make demo` -->
![demo placeholder](docs/demo-placeholder.svg)

## Results

Ten COBOL programs, three local models on an 8 GB Apple M1, up to 3 attempts each
(first try at temperature 0, seed 42). Full tables: [`results/report.md`](results/report.md)
(also as [HTML](results/report.html)). **The write-up of where the models fail, across
all 13 runs, is [`docs/findings.md`](docs/findings.md); the measurement with three
seeds, one-feature probes and every error traced to its COBOL field is
[`docs/measurement.md`](docs/measurement.md).**

| | `qwen2.5-coder:7b` | `granite4:micro` (3B) | `granite4:tiny-h` (7B MoE) |
|---|---|---|---|
| **Programs passing, first try** | **0 / 10** | **0 / 10** | **0 / 10** |
| **Programs passing after repair** | **0 / 10** | **0 / 10** | **0 / 10** |
| Final attempt compiles | 9 / 10 | 4 / 10 | 6 / 10 |
| Test cases matched (of all 271 generated) | 21 (8%) | 13 (5%) | 6 (2%) |
| Repairs that returned the same code | 7 / 20 | 11 / 20 | 10 / 20 |
| Avg LLM time per program | 461 s | 249 s | 141 s |

**No local model under 8 GB produced a single fully correct translation.** That is
the finding, not a bug: every failure is a concrete, logged difference from the
COBOL output. The models got the logic roughly right more often than the format.
Typical diffs from the repair prompts:

```diff
-SUBTOTAL  36,796.64          # COBOL: PIC 9(6)V99 has an implied decimal point
+SUBTOTAL 3,679,664.00        # Java read the digits as a whole number
-YEARS     00                 # COBOL: unedited PIC 99 keeps its leading zero
+YEARS     0
-PRINCIPAL                 0.00   # COBOL: edited fields keep their full width
+PRINCIPAL 0.00
```

The qwen code model wrote Java that compiled far more often (9 of 10) but then failed
on fixed-width output formatting. The Granite models more often failed to compile
(invented APIs, missing imports) or fell back to `double`, which the static check
rejects.

**Repair strategy.** Phase 1 replayed the failing answer as the model's own turn,
and `granite4:micro` returned identical code in 15 of 20 repairs. Phase 2 repairs
in a fresh prompt that quotes the failing code, at temperature 0.4 with a new seed
per attempt. For the same model, repeats fell to 11 of 20, compiling programs rose
from 3 to 4, and matched cases from 0 to 13. The changes were real, but too small to
turn any program into a pass. Both runs are in the report
(`--repair-strategy replay` reproduces Phase 1).

**Formatting examples.** Since formatting was the main failure, a follow-up run added
17 worked DISPLAY examples to the prompt (`--prompt-variant examples`): a PIC, a
value and GnuCOBOL's exact output, for example `PIC 9(2)` value 0 → `[00]` and
`PIC ZZ,ZZ9.99` value 0 → `[     0.00]`. A test compiles the examples with `cobc`, so
they are the compiler's real output. Nothing else changed (same models, seeds,
inputs, repair strategy).

| | `qwen2.5-coder:7b` | | `granite4:tiny-h` | |
|---|---|---|---|---|
| | without | **with examples** | without | **with examples** |
| Programs passing | 0 / 10 | **0 / 10** | 0 / 10 | **0 / 10** |
| Final attempt compiles | 9 / 10 | 9 / 10 | 6 / 10 | 3 / 10 |
| Test cases matched (of 271) | 21 (8%) | 35 (13%) | 6 (2%) | 6 (2%) |
| Repairs that returned the same code | 7 / 20 | 4 / 20 | 10 / 20 | 6 / 20 |
| Avg LLM time per program | 461 s | 731 s | 141 s | 244 s |

The examples did not make any program pass. For qwen, matched cases rose from 21 to
35, mostly PAYROLL (3 → 10 of 28) and CURRENCY (no longer a compile error, 7 of 33),
while INVENTORY went from compiling to not compiling. The same mistakes the
examples address still appear in the diffs, e.g. `COMMAS 0` for `00` and `[]` for a
10-character field. For `tiny-h`, fewer programs compiled (6 → 3) and
three ended on floating point. Each figure is one sample per program. Rerun with
three seeds, qwen's base prompt matched 21, 28 and 34 cases, so the examples'
35 is only just outside the noise.

**A formatting helper.** The next step took formatting away from the model.
[`Pic.java`](src/cobol_bridge/runtime/Pic.java) implements COBOL data representation:
`Pic.num` reads an input field, `Pic.fit` / `Pic.overflows` store a value the way MOVE
and COMPUTE do, and `Pic.show` returns the exact DISPLAY text, for any PIC string. It is
checked against GnuCOBOL on ~2,400 generated (PIC, value) cases per seed
([`tests/test_pic.py`](tests/test_pic.py)), including GnuCOBOL's own overflow quirks;
one quirk (a trailing sign on a negative value that truncates to zero) is documented
rather than copied. With `--prompt-variant helpers` the prompt documents the API and
`Pic.java` is compiled with the translation. This changes the task: the model now has
to write only the logic, so these columns are not directly comparable with the
plain-translation ones.

| | `qwen2.5-coder:7b` | | | `granite4:tiny-h` | | |
|---|---|---|---|---|---|---|
| | base | examples | **helper** | base | examples | **helper** |
| Programs passing | 0 / 10 | 0 / 10 | **0 / 10** | 0 / 10 | 0 / 10 | **0 / 10** |
| Final attempt compiles | 9 / 10 | 9 / 10 | 9 / 10 | 6 / 10 | 3 / 10 | 5 / 10 |
| Test cases matched (of 271) | 21 | 35 | 26 | 6 | 6 | 6 |
| Final attempt calls `Pic` | | | 8 / 10 | | | 4 / 10 |

Still no program passes. Why, from the artifacts:

- **The helper is used only partly.** qwen called `Pic` in 8 of 10 programs, and its
  money fields now match COBOL, but it printed integer counters straight from a Java
  `int` (`YEARS 0` for COBOL's `YEARS 00`).
- **The rest is logic.** LEDGER omits its header lines, CSVSPLIT gets UNSTRING field
  lengths wrong, NAMES gets INSPECT/STRING handling wrong: errors no formatting library
  can fix.
- **`tiny-h` re-implements the helper instead of calling it.** 11 of its 30 attempts
  defined their own `class Pic` despite the instruction (qwen: 0 of 30), which fails
  with `duplicate class: Pic`. On INTEREST it got stuck repeating `9`s while doing so
  until Ollama aborted the generation (token repeat limit); the harness now scores that
  as a failed attempt instead of stopping the run.

**File-based batch programs (Phase 3).** Four more programs in
[`corpus/batch/`](corpus/batch/) read and write LINE SEQUENTIAL files and share record
layouts through copybooks (a pay run, a head count with `SEARCH`, a transaction split
into two output files, a control-break sales report). Each test case is a set of input
files, and every output file is compared with GnuCOBOL's as well as stdout. Full tables:
[`results/report-batch.md`](results/report-batch.md).

| Final attempt | micro | tiny-h | tiny-h + helper | qwen | qwen + helper |
|---|---|---|---|---|---|
| Programs passing | 0 / 4 | 0 / 4 | 0 / 4 | 0 / 4 | 0 / 4 |
| Compiles | 0 / 4 | 0 / 4 | 1 / 4 | 3 / 4 | 2 / 4 |
| Test cases matched (of 119) | 0 | 0 | 0 | 0 | 0 |

No translation matched any case, not even the one with an empty input file. One qwen
translation created both output files and then deleted them before exiting.

**Where they fail.** Classifying all 300 failed attempts
([`cobol-bridge failures`](docs/findings.md)): Granite's attempts mostly do not compile
(104 of 186), and 43 of those are just a missing import such as `BigDecimal`; another
34 use floating point despite the rule. qwen's mostly compile and run but print
the wrong format (81 of 114): field widths, leading zeros, signs. Repairs rarely help:
74 of 100 translations ended at the same stage and case count they started at.

**Measuring before tuning (step 1).** The base prompt was rerun with seeds 42, 43
and 44 on the 10 programs, on 16 one-feature probe programs
([`corpus/probes/`](corpus/probes/)) and on 2 held-out programs. `cobol-bridge
diagnose` re-runs every saved attempt, tags every error, and traces each wrong output
column to the COBOL item and PIC that printed it. Full write-up:
[`docs/measurement.md`](docs/measurement.md).

| Cases matched, seeds 42 / 43 / 44 | micro | tiny-h | qwen |
|---|---|---|---|
| 10 programs (of 271) | 13 / 32 / 29 | 6 / 6 / 6 | 21 / 28 / 34 |
| 16 probes (of 354) | 0 / 0 / 0 | 0 / 0 / 8 | 12 / 17 / 15 |
| 2 held-out (of 65) | 0 / 0 / 0 | 0 / 7 / 0 | 9 / 16 / 11 |

No probe passed for any model or seed. In 11 of the 16 the wrong columns fall on the
construct being tested (a size-error branch, a `REDEFINES`, a `STRING` target), not only
on how numbers are printed. Repairs returned identical code in 35–46% of cases.

**Mechanical fixes (step 2).** The harness now adds missing JDK imports, strips prose
around the code, and answers a floating-point rejection with the BigDecimal form of each
rejected line (`--fix imports --fix prose --fix float-hints`). Both Granite models were
rerun on the same seeds. Write-up: [`docs/step2-fixes.md`](docs/step2-fixes.md).

| Cases matched, seeds 42 / 43 / 44 | micro | micro + fixes | tiny-h | tiny-h + fixes |
|---|---|---|---|---|
| 10 programs (of 271) | 13 / 32 / 29 | 7 / 16 / 20 | 6 / 6 / 6 | 13 / 13 / 6 |
| 16 probes (of 354) | 0 / 0 / 0 | 0 / 0 / 0 | 0 / 0 / 8 | 0 / 0 / 8 |
| 2 held-out (of 65) | 0 / 0 / 0 | 0 / 0 / 0 | 0 / 7 / 0 | 7 / 0 / 7 |

Still no pass, and neither model beats its step 1 range on every seed. The import fix
made 52 attempts compile, and `micro` translations ending on a compile error fell from 39
to 28 of 78, but the code that now compiles is still wrong. On the probes, `micro`'s
compile rate (12 / 11 / 10 against 7–8) is the one figure above step 1's range on every seed. The hints got `tiny-h` past
a floating-point rejection for the first time (CURRENCY, 2 seeds). `micro`'s drop is one
program: with the imports added, its repair prompt for SALESTAX showed one error instead
of eight, and the repair broke code that the longer error list had led it to rewrite
correctly.

**Focused repair feedback (step 3).** Instead of the first failing input's diff, the repair
prompt names one problem: the error seen in the most failing inputs, its output line,
columns, and the COBOL item and PIC that printed them, plus the inputs that already match
(`--feedback focused`). Both Granite models were rerun with step 2's fixes on the same seeds.
Write-up: [`docs/step3-feedback.md`](docs/step3-feedback.md).

| Cases matched, seeds 42 / 43 / 44 | micro + fixes | micro, focused | tiny-h + fixes | tiny-h, focused |
|---|---|---|---|---|
| 10 programs (of 271) | 7 / 16 / 20 | 7 / 19 / 20 | 13 / 13 / 6 | 13 / 13 / 6 |
| 16 probes (of 354) | 0 / 0 / 0 | 0 / 0 / 0 | 0 / 0 / 8 | 0 / 0 / 8 |
| 2 held-out (of 65) | 0 / 0 / 0 | 0 / 0 / 0 | 7 / 0 / 7 | 7 / 7 / 7 |

No pass, and no gain beyond the noise. `micro`'s +3 on seed 43 comes from one step 2
attempt that failed with a harness error (`Could not find or load main class Main`); re-run,
it matches 5 cases. Focused repairs removed or shrank the named problem more often (25 of 90
repairs that ran, against 16 of 96), but that almost never made a whole input match, and
45% of repairs still returned identical code under either feedback. Focused feedback stays
an option; the default is unchanged.

**Fitting on 8 GB.** `granite4:micro` (2.1 GB) and `granite4:tiny-h` (4.4 GB) ran 100%
on the GPU. `qwen2.5-coder:7b` (5.4 GB loaded) ran 85% GPU / 15% CPU, which is why it
is the slowest. `tiny-h` is the fastest because only about 1B of its 7B parameters are
active per token.

Every number above comes from [`results/results.jsonl`](results/results.jsonl) (one
record per program per run) and can be regenerated with `make eval` and
`make eval-batch`. The generated
Java, explanations and repair feedback for each attempt are in
[`results/artifacts/`](results/artifacts/).

## How it works

```mermaid
flowchart LR
    SRC[COBOL program] --> PARSE[Parse DATA DIVISION<br/>input record layout]
    PARSE --> GEN[Generate inputs<br/>boundary + seeded random]
    SRC --> COBC[cobc compile + run]
    GEN --> COBC
    COBC --> BASE[(Expected outputs)]

    SRC --> EXPLAIN[LLM: explain]
    EXPLAIN --> TRANS[LLM: translate to Java 21]
    TRANS --> CHECK{No double / float?}
    CHECK -- no --> REPAIR
    CHECK -- yes --> JAVAC[javac compile + run]
    GEN --> JAVAC
    JAVAC --> CMP{Output identical<br/>on every case?}
    BASE --> CMP
    JAVAC -- compile error --> REPAIR[LLM: repair with<br/>error or diff]
    CMP -- no --> REPAIR
    REPAIR -- up to N attempts --> CHECK
    CMP -- yes --> PASS[Verified Java]
    CMP --> JSONL[(results.jsonl)]
```

For each program in [`corpus/`](corpus/):

1. **Explain.** The model writes a plain-English summary (data layout, logic, output).
2. **Translate.** The model writes a single-file Java 21 program, given the source, its
   own explanation, the input record layout and a short list of COBOL semantics rules.
3. **Verify.** The COBOL is compiled with `cobc` and the Java with `javac`; both run on
   the same generated inputs, and their outputs must be identical.
4. **Repair.** On a compile error, a floating-point violation, a crash or an output
   mismatch, the model gets the compiler error or a unified diff for the first failing
   input and tries again, up to `--max-attempts` (default 3).
5. **Report.** One JSONL record per program: model, sampling settings, attempts,
   compile status, cases passed, tokens, latency, input and source hashes.

## Quickstart

```bash
brew install uv gnucobol openjdk@21 maven ollama
ollama serve &                 # if Ollama isn't already running
ollama pull granite4:micro
make doctor                    # checks every tool and prints versions
make demo                      # translate + verify one program
make eval                      # the whole corpus; MODEL=granite4:tiny-h to compare
make eval-batch                # the file-based batch corpus
make eval-probes               # the one-feature probe programs
make report                    # results/report*.md + .html, one set per corpus
uv run cobol-bridge failures   # failed attempts by category
make diagnose                  # re-run saved attempts, tag every error, trace fields
```

`make test` runs the unit tests without Ollama (a scripted fake model drives the loop).

## Design decisions

**Differential testing, not LLM self-assessment.** A translation is correct only if it
produces the same bytes as the original on every test input; the COBOL program
compiled by GnuCOBOL is the oracle. Inputs are derived from the record the program
`ACCEPT`s: every field at zero and at maximum width, signed fields at their most
negative, the smallest unit, both ends of every 88-level `THRU` range and the values
just outside it, every listed 88-level literal plus one that matches none, then 20
seeded random records. A case on which COBOL itself fails is dropped and counted.
The only normalisation is stripping trailing whitespace from each line (COBOL pads
`DISPLAY` fields with spaces); leading and inner spaces, signs, digits and line
counts must match exactly.

**The BigDecimal rule.** COBOL `PIC 9(5)V99` and `COMP-3` are exact decimal fixed point.
Binary `double` cannot represent 0.10 exactly, so any value that passes through it can
come out a cent off. The translation prompt requires `java.math.BigDecimal` with an
explicit scale, `RoundingMode.DOWN` for COBOL's default truncation and `HALF_UP` for
`ROUNDED`. A static check enforces it before compilation: `double`/`float` types,
floating-point literals, `Math.pow`/`round`/... and `doubleValue()` all fail the
attempt and are sent back for repair. The rule is covered by unit tests.

**Local models only.** Everything runs through Ollama's local HTTP API, defaulting to
IBM Granite 4. Temperature is 0 and the seed is fixed, and both are recorded with every
result. The provider interface (`LLMProvider.chat`) is small enough that a hosted
backend could be added without touching the pipeline.

**Process-level isolation, not a sandbox.** Generated code runs natively, through one
module ([`sandbox/runner.py`](src/cobol_bridge/sandbox/runner.py)): a fresh temporary
directory outside the repository that is deleted afterwards, no shell, a minimal
environment (no inherited secrets), a wall-clock timeout that kills the whole process
group, CPU-time and file-size limits, and capped output. This stops accidents (infinite
loops, runaway output, stray files) but it is **not** a security boundary: the code can
still read your files and use the network. That trade-off is acceptable here because
the inputs are a small corpus I wrote and reviewed, the generated programs are short
and use only the JDK, and the models run locally. Running untrusted COBOL or a hosted
model would need a container or VM.

**GnuCOBOL dialect.** Output is compared against GnuCOBOL, whose `DISPLAY` of an
unedited numeric field shows a sign and a decimal point (`PIC S9(3)V99` → `+005.50`),
unlike IBM Enterprise COBOL. The prompt states this, and the exact toolchain versions
are recorded with every result, because formatting can differ between versions.

## Toolchain used for the results

| Tool | Version |
|---|---|
| macOS (Apple M1, 8 GB) | 26.5.1 |
| GnuCOBOL (`cobc`) | 3.2.0 |
| OpenJDK | 21.0.13.1 |
| Maven | 3.10.2 (checked by `make doctor`; not needed by the Phase 1 pipeline) |
| Ollama | 0.40.15 |
| Python / uv | 3.12.15 / 0.13.5 |

CI (GitHub Actions, `ubuntu-latest`) installs GnuCOBOL from apt and Temurin 21, then
runs lint, type checks and the tests, including every corpus program under `cobc`.

## Layout

```
src/cobol_bridge/
  cli.py            translate | eval | report | failures | diagnose
  llm/              provider interface, Ollama backend, fake backend, prompts
  inputs/           DATA DIVISION parser, COPY and file I/O, test-input generator,
                    output layouts (which COBOL item printed which column)
  sandbox/          process-isolated compile/run, toolchain discovery
  pipeline/         static checks, output comparison, verification, repair loop
  report/           JSONL storage, reports, failure classifier, diagnosis, seed spread
  runtime/          Pic.java, the COBOL data helper for --prompt-variant helpers
corpus/             10 COBOL programs (see corpus/README.md and SOURCES.md)
corpus/batch/       4 file-based programs and their copybooks
corpus/probes/      16 one-feature probe programs
corpus/holdout/     2 held-out programs, not read while tuning
docs/findings.md    where the models fail, with numbers
docs/measurement.md step 1: noise bands, feature grid, every error ranked
docs/step2-fixes.md step 2: harness fixes, judged against step 1's seeds
docs/step3-feedback.md step 3: focused repair feedback against the current feedback
results/            results.jsonl and per-attempt artifacts
tests/              unit tests (no Ollama needed)
scripts/doctor.sh   toolchain check
```

## Roadmap

- **Done:** single-record corpus, repair strategies, formatting examples, the `Pic`
  helper, file I/O with copybooks, the failure analysis in `docs/findings.md`, and
  step 1's measurement (noise bands, probes, per-field diagnosis) in
  `docs/measurement.md`, and step 2's harness fixes (imports, prose, floating-point
  hints) in `docs/step2-fixes.md`, and step 3's focused repair feedback (no gain; kept
  as an option) in `docs/step3-feedback.md`.
- **Next:** repairs that return identical code (45% of them); fixes for the constructs that
  fail on their own logic (size error, `REDEFINES`, string verbs), each judged on three
  seeds and then on the held-out programs; larger models where hardware allows.

## License

Apache-2.0. See [LICENSE](LICENSE).
