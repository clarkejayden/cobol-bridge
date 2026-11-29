# Where small local models fail at COBOL-to-Java

Findings from 13 evaluation runs of cobol-bridge: 100 program translations and
300 attempts. Every number here comes from [`results/results.jsonl`](../results/results.jsonl)
and the per-attempt artifacts in [`results/artifacts/`](../results/artifacts/), and can be
regenerated:

```bash
uv run cobol-bridge report                                  # results/report*.md
uv run cobol-bridge failures --corpus corpus --final-only   # tables below
uv run cobol-bridge failures --corpus corpus/batch
```

## Setup

| | |
|---|---|
| Hardware | Apple M1, 8 GB, everything local (Ollama) |
| Models | `granite4:micro` (3B), `granite4:tiny-h` (7B MoE, ~1B active), `qwen2.5-coder:7b` |
| Programs | 10 single-record programs (`corpus/`), 4 file-based batch programs with copybooks (`corpus/batch/`) |
| Oracle | GnuCOBOL 3.2; byte-for-byte match on every generated input, trailing whitespace ignored |
| Attempts | 3 per program: first at temperature 0, two repairs with the failure fed back |
| Prompt variants | `base`, `examples` (17 worked DISPLAY examples), `helpers` (the [`Pic`](../src/cobol_bridge/runtime/Pic.java) class does field parsing, storing and DISPLAY) |

## Headline

**No model produced a single fully correct translation**: 0 of 100 program
translations passed, in any configuration. The best result for any program was
13 of 33 cases (SALESTAX, qwen with the helper). On the batch programs no translation
matched any case: 0 of 119.

The two model families fail differently, and that difference is the main finding:

| Failed attempts | Granite (micro, tiny-h) | qwen2.5-coder:7b |
|---|---|---|
| Does not compile | 104 (56%) | 22 (19%) |
| Rejected for floating point | 34 (18%) | 0 |
| Crashes or times out | 17 (9%) | 11 (10%) |
| Runs, wrong output | 30 (16%) | 81 (71%) |
| No code (aborted generation) | 1 | 0 |
| **Total** | **186** | **114** |

Granite mostly fails before a test can run. qwen writes Java that compiles and
runs, then gets COBOL's output format wrong.

## 1. Granite: Java that does not compile

The largest single cause is trivial: **43 of Granite's 104 compile failures are a
missing import**, javac's `cannot find symbol` on `BigDecimal`, `RoundingMode`,
`InputStreamReader` or `BufferedWriter`. Across all attempts, `BigDecimal` alone is
the missing symbol in 130 error lines across all saved attempts. The prompt says to import every class used.

The rest:

- **Malformed Java** (`illegal character: '`'`, `';' expected`): the code block's
  fence or prose ends up inside the program. 19 attempts (`tiny-h` 15, `micro` 4).
- **Type errors**: `int` used as a boolean (`!count`), a `BigDecimal[]` where a
  `BigDecimal` was meant, methods on `int`, wrong argument types. 21 Granite
  attempts, 18 of them `micro` (3 on the batch programs).
- **A variable declared twice**: 2 `tiny-h` attempts.
- **Methods that do not exist or are used on the wrong type**: `contains` on an array,
  `padToLength`, `Files.close(Path)`, a `FileInputStream(Path)` constructor.
- **Floating point despite the rule**: 34 attempts used `double` or floating-point
  literals and were rejected by the static check before compiling. The prompt says
  "NEVER use double" and that it is checked.

The repair loop shows these errors to the model with javac's own messages. It
rarely fixes them; see section 4.

## 2. qwen: running code, wrong COBOL formatting

When the Java runs, the first differing line is usually a formatting error, not a
wrong calculation. Final attempts on the single-record corpus, qwen's three runs:

| First difference in the output | base | examples | helper |
|---|---|---|---|
| Spacing or field width | 4 | 3 | 3 |
| Leading zeros or sign wrong | 2 | 3 | 2 |
| Wrong numeric value | 1 | 1 | 2 |
| Wrong text | 1 | 1 | 1 |
| Lines missing or extra | 0 | 0 | 1 |

Typical diffs (`-` is COBOL, `+` is the translation):

```diff
-YEARS     00                   # unedited PIC 99 keeps its leading zero
+YEARS     0
-PRINCIPAL                 0.00 # an edited field always has its full width
+PRINCIPAL 0.00
-OPENING +0000000.00            # unedited signed PIC S9(7)V99
+OPENING 0.00
-SUBTOTAL  36,796.64            # PIC 9(6)V99 has an implied decimal point
+SUBTOTAL 3679664.00
-EMPLOYEE        REJECTED: ...  # an alphanumeric field is padded to its width
+EMPLOYEE  REJECTED: ...
```

Each of these is a rule the prompt states, with an example. qwen follows the
general idea (BigDecimal, scale, rounding) and loses the exact layout.

## 3. What the prompt experiments changed

| qwen2.5-coder:7b, single-record corpus | base | examples | helper |
|---|---|---|---|
| Programs passing | 0/10 | 0/10 | 0/10 |
| Final attempt compiles | 9/10 | 9/10 | 9/10 |
| Test cases matched (of 271) | 21 | 35 | 26 |

- **Worked formatting examples** (17 PIC, value and output triples, checked against
  GnuCOBOL) raised matched cases from 21 to 35, mostly in two programs, and broke
  another. The same mistakes still appear in the diffs.
- **The `Pic` helper** takes formatting away entirely. qwen called it in 8 of 10
  programs and its money fields then matched COBOL, but it still printed integer
  counters straight from a Java `int` (`YEARS 0`). What remained were logic errors
  in `UNSTRING`, `INSPECT` and `STRING`, and missing output lines.
- **`tiny-h` re-implements the helper instead of calling it**: 11 of 30 attempts
  defined their own `class Pic` despite the instruction (qwen: 0 of 30). One of them
  got stuck repeating `9`s until Ollama aborted the generation.

Each figure is one sample per program. Step 1 later ran the base prompt with
three seeds: qwen matched 21, 28 and 34 cases, so of these variants only
`examples` lies outside the noise, by one case. See
[`measurement.md`](measurement.md).

## 4. Repair rarely changes the outcome

Comparing each translation's first attempt with its last (stage reached, then
cases matched):

| From attempt 1 to attempt 3 | Translations |
|---|---|
| Same stage and case count | 74 |
| Further (23 of them went from not running to running) | 24 |
| Worse | 2 |

Small models given a javac error or a diff mostly return a program that fails the
same way. Quoting the failing code in a fresh prompt at temperature 0.4, instead of
replaying it as the model's own answer, cut identical resubmissions for
`granite4:micro` from 15 of 20 to 11 of 20. That changed the stage reached, but not
the pass rate.

## 5. File-based programs are much harder

On the 4 batch programs (files, copybooks, control breaks, two output files), no
Granite run produced a translation that compiled except one, and none of qwen's 5
compiling translations matched any case, including the empty input file. Final
attempts:

| | micro | tiny-h | tiny-h + helper | qwen | qwen + helper |
|---|---|---|---|---|---|
| Compiles | 0/4 | 0/4 | 1/4 | 3/4 | 2/4 |
| Cases matched (of 119) | 0 | 0 | 0 | 0 | 0 |

New kinds of error appear with files:

- **Output files mishandled**: qwen's TXNSPLIT creates `GOODFILE` and `BADFILE` and
  then deletes both with `Files.deleteIfExists` before exiting.
- **Whole fields dropped from report lines**: HEADCNT's summary lost the department
  code on every line.
- **Mixed-up file APIs** (`new FileInputStream(Path)`) and fields that were never
  declared, named straight after the COBOL item (`Main.WS_PREV_REGION`).

## What this suggests

1. **Mechanical fixes would remove a large share of Granite failures.** Adding
   missing standard imports, or retrying with only the import list corrected, targets
   the single biggest compile error without asking the model to reason.
2. **Formatting is a library problem, logic is a model problem.** A tested COBOL data
   helper removes the formatting class of errors when the model uses it. The failures
   that remain (string verbs, control flow, files) are where larger models or
   decomposition (one paragraph at a time) would have to help.
3. **The repair loop needs a narrower target.** Feeding back the whole diff of the
   first failing case rarely helps a 3–7B model. Pointing at the first differing line
   and the field that produced it, or sampling several first attempts, may help more
   than repair.

## Limits of these results

- **One sample per program and configuration.** Differences of a few cases between
  runs are within noise; the zero pass rate and the family-level differences are not.
  Step 1 measured the noise: with three seeds, the base prompt's cases matched ranged
  13 to 32 for `micro` and 21 to 34 for qwen ([`measurement.md`](measurement.md)).
- **The tables here classify the first difference only.** They read javac's first
  error, or the first differing line of the first failing case. A category is the most
  visible symptom of an attempt, not a full diagnosis. Its rules are unit-tested on
  real diffs, and a held-out sample of 20 mismatches agreed with a manual reading.
  Step 1 added `cobol-bridge diagnose`, which tags every error of every attempt.
- **Corrected counts.** Step 1 taught the classifier three more javac messages.
  Recounted, 5 Granite compile failures moved from "other" to type errors and 2 to
  "declared twice"; section 1 shows the corrected numbers. No stage totals changed.
- **GnuCOBOL is the oracle, not IBM Enterprise COBOL.** Unedited signed DISPLAY and
  some editing edge cases differ between compilers; the prompt states the GnuCOBOL
  behaviour.
- **Small corpus, self-written programs.** 14 programs written for this project, not
  production code. They are short, so results on real systems would likely be worse.
- **8 GB of memory limits the models.** Larger models, which would likely do better,
  were not tested.
