# Step 3: repair feedback that names one problem

When a translation compiles and runs but prints the wrong output, the repair prompt so far
("full" feedback) shows the unified diff of the first failing test input. Step 1
([`measurement.md`](measurement.md)) found that each wrong program usually has several
problems at once, and that repairs often return the same code. Step 3 tries telling the model
one thing to fix, precisely ("focused" feedback,
[`pipeline/focused.py`](../src/cobol_bridge/pipeline/focused.py)):

- **one problem:** of all the failing inputs, the (error kind, COBOL field, PIC) seen in the most
  of them, classified with the same rules as the failure report;
- **named precisely:** the output line as a two-line diff, the columns, and the COBOL item and
  PIC that printed them, traced from the `DISPLAY`/`WRITE` layout ("COBOL prints columns 8-19
  of this line from OUT-TOTAL PIC Z,ZZZ,ZZ9.99 (12 characters)"); for a crash, the exception;
- **what already works:** how many inputs match, by name, and "keep what makes them work".

Only the run-stage repair prompt changes. Compile errors and floating-point rejections are
reported as before, so the two configurations differ in exactly this.

**Setup:** step 2's configuration (base prompt, fresh repair, fixes `imports`, `prose` and
`float-hints`) plus `--feedback focused`. `granite4:micro` and `granite4:tiny-h`, seeds 42, 43
and 44, the 10 programs, the 16 probes and the 2 held-out programs: 18 runs, 168
translations, at commit `028e760`. The baseline is step 2's 18 runs, the same configuration
with full feedback. The first attempt runs at temperature 0, so it is the same code in both;
the configurations can only differ from the first repair after a run-stage failure. 185
repair prompts used the focused feedback.

## Headline

**No translation passed, and focused feedback does not clear the plan's bar for an
improvement** (better than the baseline on every seed). Cases matched are the same on 5 of
the 6 main-set runs.

| Cases matched, seeds 42 / 43 / 44 | micro, full | micro, focused | tiny-h, full | tiny-h, focused |
|---|---|---|---|---|
| 10 programs (of 271) | 7 / 16 / 20 | 7 / 19 / 20 | 13 / 13 / 6 | 13 / 13 / 6 |
| 16 probes | 0 / 0 / 0 | 0 / 0 / 0 | 0 / 0 / 8 | 0 / 0 / 8 |
| 2 held-out (of 65) | 0 / 0 / 0 | 0 / 0 / 0 | 7 / 0 / 7 | 7 / 7 / 7 |

| Final attempt compiles, seeds 42 / 43 / 44 | micro, full | micro, focused | tiny-h, full | tiny-h, focused |
|---|---|---|---|---|
| 10 programs | 5 / 7 / 5 | 5 / 7 / 5 | 7 / 6 / 6 | 7 / 6 / 6 |
| 16 probes | 12 / 11 / 10 | 11 / 11 / 9 | 13 / 13 / 12 | 13 / 12 / 13 |
| 2 held-out | 1 / 1 / 1 | 1 / 1 / 1 | 1 / 0 / 1 | 1 / 1 / 1 |

- **The one main-set difference, `micro` seed 43 (16 → 19), is not the feedback.** It is two
  programs moving in opposite directions: LOAN 0 → 5 and PAYROLL 2 → 0. LOAN's 0 in step 2
  is a harness failure. Its third attempt was recorded as `Could not find or load main class
  Main` on all 23 inputs. The code declares `public class Main`, and re-running it gives 5
  of 23, like its first two attempts. Counting that, step 2 had 21 on seed 43 and focused
  feedback 19. Of the 1008 attempts of steps 2 and 3, this is the only one whose re-run
  differs from its record (section 2). Its cause is not known.
- **Probes:** cases matched are identical. `micro`'s compile rate is 1 lower on two seeds,
  because 6 focused repairs (3 with full feedback) returned code that no longer compiled
  (section 1).
- **Held-out:** totals only; the diffs were not read. `tiny-h`'s 7 cases appear on all three
  seeds instead of two. That is no better than the best baseline seed, so it is not an
  improvement by the plan's rule, and two programs are too few to read more into.

Full tables, per program and per run: `results/report-step3.md`,
`results/report-step3-probes.md`, `results/report-step3-holdout.md`. Error diagnosis:
`results/diagnosis-{corpus,probes,holdout}-focused.md`.

## 1. What the repairs did

Every repair that followed a run-stage failure, on the 10 programs and the probes (held-out
left out). For both configurations, the "main problem" is the one focused feedback picks:
the (error kind, field, PIC) in the most failing inputs. Under full feedback, the model saw
only the first failing input's diff, which may or may not show it. Recomputed from the
re-run attempts, it matches the problem each focused prompt named on every repaired
attempt.

| | micro, full | micro, focused | tiny-h, full | tiny-h, focused |
|---|---|---|---|---|
| Repairs after a run-stage failure | 76 | 72 | 112 | 110 |
| ... returned the same code | 32 | 28 | 53 | 54 |
| ... no longer compiled or ran | 3 | 6 | 4 | 4 |
| ... ran | 41 | 38 | 55 | 52 |
| Of those that ran: main problem gone | 5 | 6 | 9 | 11 |
| ... in fewer inputs | 0 | 3 | 2 | 5 |
| ... in as many inputs or more | 36 | 29 | 44 | 36 |
| More inputs matched than before | 0 | 0 | 1 | 3 |
| Fewer inputs matched than before | 0 | 1 | 0 | 1 |

- **Focused repairs remove or shrink the named problem more often:** 25 of 90 repairs that
  ran, against 16 of 96 with full feedback. This is the effect the change was meant to have,
  and it is present in both models.
- **It almost never turns into a matching input.** An input matches only when every line is
  right. These programs have several problems each, so removing one leaves the input failing.
  3 focused repairs matched more inputs and 2 matched fewer, against 1 and 0.
- **"Keep what makes them work" mostly held:** 2 focused repairs broke an input that matched
  before (none with full feedback).
- **Repairs return identical code as often as before:** 82 of 182 focused repairs (45%), 85
  of 188 with full feedback (45%). Naming the problem does not make the model change the code
  more often. In step 1 this was already the largest single loss.

The per-category view (`results/diagnosis-*-focused.md`, "What each repair did to the error
it was shown") agrees.

## 2. Re-running the attempts

`cobol-bridge diagnose` re-ran every attempt of the 18 runs (504) with the same fixes. Every
one stopped at the stage it was recorded at. Together with step 2's 504, 1007 of 1008 also
matched the recorded number of inputs. The exception is the step 2 LOAN attempt in the
headline.

## What this means

- **Focused feedback works as a mechanism and not as a result.** The model fixes the named
  problem somewhat more often, but on these models and programs that does not reach whole
  matching inputs within three attempts.
- **Keep it as an option (`--feedback focused`), not the default.** The default stays `full`,
  so earlier results stay comparable.
- **The larger obstacle is unchanged:** almost half of all repairs return the code they were
  given. Feedback wording does not move this. Something that does not rely on the model
  choosing to change its code might, for example a different repair strategy or a larger
  model.
