# Step 1: measuring where the models fail

Before changing prompts or the harness, this step measures the baseline
carefully enough that a later change can be judged against it:

- the same configuration run with three seeds, to get a noise band;
- 16 one-feature probe programs, to see which COBOL constructs fail;
- every error of every attempt tagged, not just the first;
- every wrong output column traced back to the COBOL item and PIC that printed it;
- what each repair did to the error it was shown.

27 runs, 756 attempts, all with the `base` prompt and `fresh` repair, 3 attempts
per program. Every number comes from [`results/results.jsonl`](../results/results.jsonl)
and the saved attempts, and can be regenerated:

```bash
uv run cobol-bridge report                              # results/report*.md (noise bands, grids)
uv run cobol-bridge diagnose --corpus corpus            # results/diagnosis-corpus-base.md
uv run cobol-bridge diagnose --corpus corpus/probes     # results/diagnosis-probes-base.md
```

The diagnosis re-runs every saved attempt. All 756 reached the same stage as
when they were recorded, and the regenerated test inputs matched the recorded
hashes, so the tags describe the attempts that were scored.

## Headline

- **Still no passing translation.** 0 of 252 program translations passed:
  10 main programs, 16 probes and 2 held-out programs, 3 models, 3 seeds.
- **The seed matters as much as most prompt changes did.** `granite4:micro`
  matched 13, 32 and 29 cases on the same 10 programs with seeds 42, 43 and 44.
  Phase 3's best prompt change (qwen with worked examples, 35 cases) sits just
  above qwen's base band of 21 to 34.
- **Most probes fail on their own feature**, not only on how numbers are printed.
  In 11 of 16 probes the wrong columns land on the construct the probe tests
  (a size-error branch, a redefined field, a `STRING` target).
- **Repairs return identical code 35 to 46% of the time**, depending on the model.

## 1. Noise bands

Same programs, same test inputs; only the sampling seed changes. Attempt 1 runs
at temperature 0, so seed 42 reproduced phase 3 exactly (13, 21 and 6 cases);
the spread comes from the two repair attempts.

| Main corpus (10 programs, 271 cases) | Seeds 42, 43, 44: cases matched | Final attempt compiles |
|---|---|---|
| `granite4:micro` | 13, 32, 29 (range 13 to 32) | 4, 8, 4 of 10 |
| `granite4:tiny-h` | 6, 6, 6 | 6, 5, 6 of 10 |
| `qwen2.5-coder:7b` | 21, 28, 34 (range 21 to 34) | 9, 9, 10 of 10 |

| Probes (16 programs, 354 cases) | Cases matched | Final attempt compiles |
|---|---|---|
| `granite4:micro` | 0, 0, 0 | 8, 7, 7 of 16 |
| `granite4:tiny-h` | 0, 0, 8 | 13, 13, 13 of 16 |
| `qwen2.5-coder:7b` | 12, 17, 15 | 12, 12, 14 of 16 |

**What this means for the next steps.** A change has to beat the top of the
band, not the seed-42 number: for qwen on the main corpus that is 34 cases, for
micro 32. Phase 3's prompt variants measured one seed each (qwen: base 21,
examples 35, helper 26); against this band only the examples variant is outside
it, by one case. Changes will be evaluated on all three seeds.

## 2. Feature × model grid

Every probe failed for every model and seed, so pass/fail alone says nothing.
Each cell below gives the number of the 9 attempts (3 seeds × 3 attempts) that
compiled and ran, and where the wrong output columns of those attempts fall,
traced to the COBOL item. Full per-case numbers are in
[`results/report-probes.md`](../results/report-probes.md).

| Probe | `micro` | `tiny-h` | `qwen` | Fails on its own feature? |
|---|---|---|---|---|
| `DISP9` unedited numbers | 0/9 ran (missing import) | 9/9: implied decimal `9(3)V99`, leading zeros `99` | 8/9: same fields | yes |
| `DISPS` signed numbers | 0/9 (missing import) | 7/9: `S9(5)V99`, `S9(3)` | 0/9 (import, type errors) | yes |
| `EDITZ` zero suppression | 2/9 | 0/9 (type errors) | 9/9: `ZZ9`, `***,**9.99`, `ZZZ,ZZ9.99` | yes |
| `EDITSGN` edited signs | 3/9 | 0/9 (type errors) | 7/9: `ZZ,ZZ9.99-`, `-ZZ,ZZ9.99`, `CR` | yes |
| `SIZEERR` `ON SIZE ERROR` | 4/9: wrong branch message | 9/9: wrong branch, lines missing | 4/9: wrong branch | yes |
| `REDEF` `REDEFINES`, `IS NUMERIC` | 0/9 (type errors) | 9/9: redefined `WS-MM`, `WS-YYYY` | 9/9: `IS NUMERIC` branch | yes |
| `STRNG` `STRING ... POINTER` | 6/9: `NumberFormatException` | 9/9: `StringIndexOutOfBounds` | 9/9: target `WS-OUT`, pointer `WS-PTR` | yes |
| `UNSTR` `UNSTRING ... TALLYING` | 4/9 | 9/9: `StringIndexOutOfBounds` | 9/9: targets `X(8)` (up to 11/14 cases) | yes |
| `INSPCT` `INSPECT` | 6/9: `X(20)` text, `99` counts | 9/9: same | 9/9: same (up to 8/13 cases) | yes |
| `EVAL` `EVALUATE ... ALSO` | 1/9 | 9/9: `IllegalFormatConversion` | 8/9: wrong `GROUP` branch, fee `ZZ9` | yes |
| `MOVEX` padding, truncation | 6/9: `NumberFormatException` | 9/9: `X(14)`, `X(4)`, `X(12)` | 9/9: same fields | yes |
| `TABSRCH` `SEARCH ... AT END` | 6/9: rate `9.999`, `NOT FOUND` branch | 9/9: same | 9/9: rate `9.999` only (5/13 cases) | Granite yes; qwen display only |
| `CTLBRK` control break | 1/9 | 2/9 | 8/9: edited totals `ZZZ,ZZ9.99` | qwen: display only |
| `READEND` `READ ... AT END` | 0/9 (type errors) | 9/9: runtime exception | 6/9: edited count and total | qwen: display only |
| `ROUNDING` `ROUNDED` | 1/9 | 6/9: line missing, edited result | 9/9: edited result | cannot tell |
| `WRITEFR` `WRITE ... FROM` | 4/9: edited count | 5/9: edited count, `X(4)` | 0/9 (floating point rejected) | partly |

Two things the grid shows:

1. **The constructs that fail are not only formatting.** Size-error handling,
   `REDEFINES`, the string verbs, `EVALUATE` and `MOVE` padding all produce the
   wrong branch or the wrong text in the models that run. A formatting helper
   alone (phase 3's `Pic`) would not fix these probes.
2. **In three probes qwen gets the control flow right and the printing wrong.**
   In `TABSRCH`, `CTLBRK` and `READEND`, none of qwen's wrong columns is a
   message from the wrong branch: they are edited numeric fields (and, in
   `TABSRCH`, the padding of a 2-character code). Some of its `CTLBRK` and
   `READEND` attempts also crashed parsing input (`NumberFormatException`).

**A limit of the probes:** `ROUNDING` prints its results through an edited
field, so a rounding error and an editing error look the same. It should print
an unedited field as well. The same applies, less strongly, to `WRITEFR`.

## 3. Errors per model, ranked

All failed attempts on the main corpus and the probes (234 per model), counted
by the number of attempts showing each kind of error. An attempt can show
several. Counting lines instead would be dominated by a few long outputs (one
`micro` attempt printed 411,592 extra lines).

**`granite4:micro`**: 153 of 234 failed attempts stopped at compile.

1. Missing import: 80 (34%)
2. Type error: 69 (29%)
3. Wrong text: 35 (15%)
4. Runtime exception: 33 (14%)
5. Wrong numeric value: 30 (13%)

**`granite4:tiny-h`**: 151 of 234 ran; 18 were rejected for floating point.

1. Wrong text: 91 (39%)
2. Leading zeros or sign wrong: 58 (25%)
3. Runtime exception: 56 (24%)
4. Wrong numeric value: 53 (23%)
5. Lines missing or extra: 44 (19%)

**`qwen2.5-coder:7b`**: 191 of 234 ran.

1. Wrong numeric value: 142 (61%)
2. Same digits, decimal point or grouping wrong: 116 (50%)
3. Wrong text: 103 (44%)
4. Spacing or field width: 101 (43%)
5. Leading zeros or sign wrong: 85 (36%)

**Which COBOL items print the wrong columns**, by attempts that ran:

| Kind of item | `micro` (76 ran) | `tiny-h` (151) | `qwen` (191) |
|---|---|---|---|
| Edited (`Z`, `,`, `.`) | 31 | 37 | 99 |
| Unedited numeric | 9 | 64 | 81 |
| Alphanumeric | 10 | 48 | 77 |
| Literal (wrong message, so wrong branch) | 28 | 57 | 41 |
| Edited with sign | 7 | | 22 |

For `micro`, the first target is still mechanical: 80 attempts missing an
import. For qwen, edited numeric fields are the largest group; for `tiny-h`,
unedited numeric fields (leading zeros, sign, implied decimal point).

## 4. What repairs did

Each repair was shown one error (the first failing case or javac's message).
Did that error go away in the next attempt? Main corpus and probes, 156 repairs
per model:

| | `micro` | `tiny-h` | `qwen` |
|---|---|---|---|
| Target error gone | 45 | 33 | 37 |
| Target reduced | 17 | 5 | 22 |
| Target stayed | 28 | 46 | 35 |
| Identical code returned | 63 (40%) | 71 (46%) | 54 (35%) |
| Failed at an earlier stage | 3 | 1 | 8 |

"Gone" does not mean fixed: in all 252 translations the final attempt still
failed. The error shown went away and another one took its place, or the
program now stopped before reaching it.

## 5. Held-out programs

Two programs (`INVOICE`, `SHIPPING`) were written before any tuning. Only their
scores are reported; their diffs are not read while tuning.

| Held-out (2 programs, 65 cases) | Seeds 42, 43, 44: cases matched |
|---|---|
| `granite4:micro` | 0, 0, 0 |
| `granite4:tiny-h` | 0, 7, 0 |
| `qwen2.5-coder:7b` | 9, 16, 11 |

## What changes next

The grid and the ranked lists point at three targets, in order of how many
failed attempts each could remove:

1. **Granite compile errors** (missing imports, type errors): 140 of `micro`'s
   234 failed attempts show one or both. These are mechanical.
2. **Printing numeric fields** (edited and unedited): the largest kind of wrong
   column for `tiny-h` and qwen, and the only remaining error in three of
   qwen's probes.
3. **Constructs with their own logic** (size error, `REDEFINES`, the string
   verbs, `EVALUATE`, `MOVE` padding): these fail even when printing is right,
   so they need their own fix, not a formatting one.

Each change will be judged on all three seeds against the bands in section 1,
and then on the held-out programs.

## Changes to the error classifier in this step

Every javac error is now tagged, not just the first, and three more javac
messages are recognised (wrong argument types, early end of file, a variable
declared twice). Recounted on the phase 3 runs, 5 Granite attempts move from
"other" to type errors and 2 `tiny-h` attempts to "declared twice";
[`findings.md`](findings.md) has been corrected.
