# Step 2: mechanical fixes in the harness

Step 1 ([`measurement.md`](measurement.md)) found that many Granite attempts fail for
reasons a program can fix without a model: a missing `import`, prose around the code,
or a floating-point rejection that the model then repeats. Step 2 adds three such
fixes to the harness ([`pipeline/fixes.py`](../src/cobol_bridge/pipeline/fixes.py))
and reruns both Granite models with them on the same three seeds.

| Fix | What it does |
|---|---|
| `imports` | When javac reports `cannot find symbol` for a known JDK class (`BigDecimal`, `RoundingMode`, `List`, ...), add its `import` line and compile again. |
| `prose` | Remove text before the program's first line and after its last `}`, before the floating-point check. |
| `float-hints` | Not a code change. When the floating-point check rejects a line, the repair prompt gives the BigDecimal form for each rejected line (for example `new BigDecimal("0.05")`, or `x.pow(n)` for `Math.pow`) instead of the general rule. |

A fourth fix in the plan (rejecting a redefined `class Pic` early) was not built, because it
applies only to the helper prompt, which step 1 did not measure.

Every attempt records which fixes fired and the stage it would have stopped at
without them (`fixes_applied`, `stage_before_fixes`); the model's own code is kept next to
the fixed code (`attempt-N.model.java`). A run with fixes is reported as its own
configuration (`fresh repair, fixes: float-hints, imports, prose`).

**Setup:** `granite4:micro` and `granite4:tiny-h`, base prompt, fresh repair, seeds 42, 43
and 44, the 10 programs, the 16 probes and the 2 held-out programs: 18 runs, 168
translations, all at commit `479ca08`. The baseline is step 1's 18 Granite runs with the
same models, seeds and inputs. qwen was not rerun; step 1's offline check found only 1
of its 90 main-set attempts would change.

The three fixes ran as one configuration, not three, so their effects are separated by
which fix fired on which attempt, not by separate runs.

## Headline

**No translation passed, with or without the fixes. Neither model clears the plan's bar
for an improvement** (better than the baseline's range on every seed).

| Cases matched, seeds 42 / 43 / 44 | micro, base | micro, fixes | tiny-h, base | tiny-h, fixes |
|---|---|---|---|---|
| 10 programs (of 271) | 13 / 32 / 29 | 7 / 16 / 20 | 6 / 6 / 6 | 13 / 13 / 6 |
| 16 probes (of 354) | 0 / 0 / 0 | 0 / 0 / 0 | 0 / 0 / 8 | 0 / 0 / 8 |
| 2 held-out (of 65) | 0 / 0 / 0 | 0 / 0 / 0 | 0 / 7 / 0 | 7 / 0 / 7 |

| Final attempt compiles, seeds 42 / 43 / 44 | micro, base | micro, fixes | tiny-h, base | tiny-h, fixes |
|---|---|---|---|---|
| 10 programs | 4 / 8 / 4 | 5 / 7 / 5 | 6 / 5 / 6 | 7 / 6 / 6 |
| 16 probes | 8 / 7 / 7 | 12 / 11 / 10 | 13 / 13 / 13 | 13 / 13 / 12 |
| 2 held-out | 1 / 1 / 1 | 1 / 1 / 1 | 0 / 1 / 0 | 1 / 0 / 1 |

- **`micro` compiles more often and matches fewer cases.** Over the main set and the
  probes, translations that end at a compile error fell from 39 to 28 of 78, and those
  that run rose from 38 to 50. But main-set cases fell on every seed, and almost all of the
  drop is one program, SALESTAX (section 3). Without SALESTAX, `micro` matched 2 / 21 / 18
  cases without the fixes and 7 / 16 / 20 with them.
- **`tiny-h` gains on two seeds, from one program.** CURRENCY was rejected for floating
  point on every seed before; with the hints it runs and matches 7 of 33 cases on seeds
  42 and 43. Seed 44 stays at 6, inside the baseline's band, so this is not an improvement
  by the plan's rule.
- **The one measure that clears the bar is `micro`'s compile rate on the probes:** 12 / 11 /
  10 final attempts compile against 7–8 before, above the baseline's range on every seed.
  No probe matched more cases, though: the code that now compiles prints the wrong output
  (section 4).
- **Held-out:** reported as totals only; the diffs were not read. `tiny-h`'s 7 cases appear
  on two seeds instead of one; `micro` matches nothing either way.

Full tables, per program and per seed: `results/report-step2.md`,
`results/report-step2-probes.md`, `results/report-step2-holdout.md`. Error diagnosis
with the fixes: `results/diagnosis-{corpus,probes,holdout}-fixes.md`.

## 1. How often each fix fired

All attempts of the 18 runs with fixes (3 per translation):

| Model | Set | Attempts | `imports` fired | ... and the attempt then compiled | `prose` fired |
|---|---|---|---|---|---|
| micro | 10 programs | 90 | 16 | 6 | 0 |
| micro | probes | 144 | 32 | 23 | 0 |
| micro | held-out | 18 | 6 | 0 | 0 |
| tiny-h | 10 programs | 90 | 9 | 6 | 0 |
| tiny-h | probes | 144 | 21 | 14 | 0 |
| tiny-h | held-out | 18 | 3 | 3 | 0 |

The import fix fired on 54 of `micro`'s 252 attempts and 33 of `tiny-h`'s; 29 and 23 of
those then compiled with no other change. The rest had another compile error as well.
The prose fix never fired: the models wrapped their code in a fence every time.

## 2. Floating-point hints

What the next attempt did after a floating-point rejection (10 programs and probes):

| Model | Config | Rejections followed by a repair | Next attempt got past the check | Next attempt repeated the code |
|---|---|---|---|---|
| micro | base | 4 | 2 | 0 |
| micro | hints | 3 | 3 | 0 |
| tiny-h | base | 12 | 0 | 8 |
| tiny-h | hints | 10 | 2 | 3 |

Before, `tiny-h` never got past a floating-point rejection, and repeated the same code in 8 of
12 repairs. With the hints, it got past twice (both CURRENCY) and repeated itself 3 times.
PAYROLL still ends on floating point on every seed. The numbers are small: 10 rejections in
all.

## 3. SALESTAX: a fix that removed a useful signal

`micro`'s first attempt at SALESTAX is the same code with and without the fixes (it runs at
temperature 0), on all three seeds. It misses the `BigDecimal` and `RoundingMode` imports
and calls `.stream()` on a `String[][]`.

- **Without the fixes**, javac reports 8 errors, mostly the missing imports. The repair
  rewrites the program and it runs, matching 11 of 33 cases, on every seed.
- **With the fixes**, the harness adds the imports and the repair prompt shows the single
  remaining error, `.stream()` on an array. The repair rewrites the rate table with array
  initialisers in the wrong place (`{"CA", "7.25"},` as a statement), which gives 14
  errors, and the third attempt fails the same way, on every seed.

So for this program, the long error list led to a full rewrite that worked, and the
one-line error led to a small edit that did not. SALESTAX lost 33 cases over the three
seeds; the other nine programs gained 2, for a net drop from 74 to 43.

Is this general? Compile failures followed by a repair, 10 programs and probes:

| Model | Compile failures | Next attempt compiled |
|---|---|---|
| micro, base | 114 | 33 (29%) |
| micro, fixes: failures the import fix had already shortened | 18 | 5 (28%) |
| micro, fixes: other failures | 59 | 18 (31%) |
| tiny-h, base | 49 | 15 (31%) |
| tiny-h, fixes: failures the import fix had already shortened | 9 | 3 (33%) |
| tiny-h, fixes: other failures | 25 | 2 (8%) |

Repairs after a shortened error list did as well as other repairs, so SALESTAX is
one program, not a pattern in these runs. The drop for `tiny-h`'s other failures (31% to
8%) may only be selection: with the fixes, the failures left for the model no longer
include the ones that were just a missing import, which are the easiest to repair. These
runs cannot separate the two.

## 4. Where the errors went

`cobol-bridge diagnose` re-ran all 504 attempts of the 18 runs with the fixes enabled; every one
stopped at the stage it was recorded at. (Step 3 later checked case counts too: one
attempt, `micro` seed 43 LOAN attempt 3, was recorded as `Could not find or load main class
Main` on every input but matches 5 of 23 when re-run, so that seed's 16 would be 21. See
[`step3-feedback.md`](step3-feedback.md).) Failed attempts showing each error, before → after
(of 90 attempts per model on the 10 programs, 144 on the probes):

| Error | micro, 10 programs | tiny-h, 10 programs | micro, probes | tiny-h, probes |
|---|---|---|---|---|
| used floating point | 5 → 3 | 18 → 14 | 0 → 0 | 0 → 0 |
| compile: missing import | 23 → 0 | 13 → 0 | 57 → 3 | 17 → 0 |
| compile: type error | 29 → 33 | 16 → 16 | 40 → 47 | 23 → 23 |
| compile: malformed Java | 1 → 7 | 0 → 0 | 2 → 2 | 0 → 0 |
| runtime exception | 13 → 13 | 9 → 12 | 20 → 21 | 47 → 48 |
| output: spacing / field width | 14 → 15 | 18 → 22 | 10 → 32 | 14 → 18 |
| output: same digits, decimal point or grouping wrong | 13 → 10 | 2 → 6 | 12 → 35 | 39 → 43 |
| output: wrong numeric value | 19 → 26 | 17 → 24 | 11 → 38 | 36 → 41 |
| output: wrong text | 13 → 18 | 29 → 29 | 22 → 48 | 62 → 63 |

- **Missing imports are gone** except 3 `micro` probe attempts. The others were fixed without
  touching the program's logic.
- **On the probes, `micro`'s failures moved from compiling to output,** as the plan expected:
  the attempts that now compile get spacing, decimal points and values wrong. This is
  where qwen already was in step 1.
- **The new malformed-Java errors on the 10 programs** (1 → 7) are SALESTAX's broken rate
  table, section 3.

Full tables: `results/diagnosis-{corpus,probes,holdout}-fixes.md`, against step 1's
`results/diagnosis-*-base.md`.

## What this means for step 3

- **Keep `imports` and `float-hints` on.** They do what they claim: the import fix turned 52
  attempts into compiling code without changing their logic, and the hints were the only
  change that got `tiny-h` past a floating-point rejection. Neither raised cases matched
  beyond the noise, because the code that now compiles is still wrong in other ways.
- **`prose` costs nothing and did nothing.** Keep it as a guard.
- **Step 3 (feedback that names the cause, one problem per repair) should be tested
  against the current feedback, not assumed better.** SALESTAX shows that less feedback can
  make a repair worse. Section 3's table finds no general effect in these runs, but the
  numbers are small.
