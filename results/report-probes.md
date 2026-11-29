# cobol-bridge results: `corpus/probes`

Latest run per model and configuration (repair strategy, prompt variant). A program passes only if the Java output matches GnuCOBOL byte for byte on every generated input.

## Summary

|  | `qwen2.5-coder:7b`<br>fresh repair | `granite4:tiny-h`<br>fresh repair | `granite4:micro`<br>fresh repair |
|---|---|---|---|
| Pass rate, first try | 0/16 (0%) | 0/16 (0%) | 0/16 (0%) |
| Pass rate, after repair | 0/16 (0%) | 0/16 (0%) | 0/16 (0%) |
| Final attempt compiled | 14/16 (88%) | 13/16 (81%) | 7/16 (44%) |
| Test cases passed (compiled programs) | 15/306 | 8/285 | 0/142 |
| Test cases passed (all generated) | 15/354 (4%) | 8/354 (2%) | 0/354 (0%) |
| Avg attempts | 3.00 | 3.00 | 3.00 |
| Repairs repeating previous code | 11/32 (34%) | 14/32 (44%) | 15/32 (47%) |
| Avg LLM time / program | 209 s | 87 s | 89 s |
| Tokens (whole corpus) | 136,350 | 120,664 | 120,184 |

## Where attempts stopped

Every attempt (first try and repairs) by the stage it reached.

|  | `qwen2.5-coder:7b`<br>fresh repair | `granite4:tiny-h`<br>fresh repair | `granite4:micro`<br>fresh repair |
|---|---|---|---|
| wrong output / crash | 39 | 37 | 15 |
| compile error | 6 | 11 | 33 |
| used floating point | 3 | 0 | 0 |

## Per program

`PASS (n)`: passed on attempt n. `FAIL k/m`: compiled and ran, k of m cases matched.

|  | `qwen2.5-coder:7b`<br>fresh repair | `granite4:tiny-h`<br>fresh repair | `granite4:micro`<br>fresh repair |
|---|---|---|---|
| CTLBRK | FAIL 0/28 | FAIL 0/28 | FAIL: compile error |
| DISP9 | FAIL 1/23 | FAIL 0/23 | FAIL: compile error |
| DISPS | FAIL: compile error | FAIL: compile error | FAIL: compile error |
| EDITSGN | FAIL 0/22 | FAIL: compile error | FAIL 0/22 |
| EDITZ | FAIL 0/23 | FAIL: compile error | FAIL 0/23 |
| EVAL | FAIL 0/28 | FAIL 0/28 | FAIL: compile error |
| INSPCT | FAIL 8/13 | FAIL 8/13 | FAIL 0/13 |
| MOVEX | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 |
| READEND | FAIL 0/24 | FAIL 0/24 | FAIL: compile error |
| REDEF | FAIL 1/24 | FAIL 0/24 | FAIL: compile error |
| ROUNDING | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 |
| SIZEERR | FAIL 0/23 | FAIL 0/23 | FAIL: compile error |
| STRNG | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 |
| TABSRCH | FAIL 5/13 | FAIL 0/13 | FAIL 0/13 |
| UNSTR | FAIL 0/14 | FAIL 0/14 | FAIL: compile error |
| WRITEFR | FAIL: used floating point | FAIL 0/24 | FAIL: compile error |

## Runs

- `20261129T183047Z-qwen2.5-coder-7b`: qwen2.5-coder:7b (fresh repair)
- `20261129T173045Z-granite4-tiny-h`: granite4:tiny-h (fresh repair)
- `20261129T180033Z-granite4-micro`: granite4:micro (fresh repair)

## Repeated runs: corpus/probes

The same configuration run with different seeds. Only the sampling seed changes; programs and test inputs are identical. The first attempt runs at temperature 0, so most of the spread comes from the repair attempts.

| Model, configuration | Seeds | Programs passing | Final attempt compiles | Test cases matched |
|---|---|---|---|---|
| `granite4:micro`, fresh repair | 42, 43, 44 | 0, 0, 0 of 16 | 8, 7, 7 (range 7 to 8) | 0, 0, 0 of 354 |
| `granite4:tiny-h`, fresh repair | 42, 43, 44 | 0, 0, 0 of 16 | 13, 13, 13 | 0, 0, 8 (range 0 to 8) of 354 |
| `qwen2.5-coder:7b`, fresh repair | 42, 43, 44 | 0, 0, 0 of 16 | 12, 12, 14 (range 12 to 14) | 12, 17, 15 (range 12 to 17) of 354 |

## Per program across seeds: corpus/probes

Each cell: the seeds in which the program passed, then the range of test cases matched by the final attempt across seeds.

| Program | `granite4:micro`<br>fresh repair | `granite4:tiny-h`<br>fresh repair | `qwen2.5-coder:7b`<br>fresh repair |
|---|---|---|---|
| `CTLBRK` | pass 0/3 · 0 of 28 | pass 0/3 · 0 of 28 | pass 0/3 · 0 to 1 of 28 |
| `DISP9` | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 | pass 0/3 · 0 to 1 of 23 |
| `DISPS` | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 |
| `EDITSGN` | pass 0/3 · 0 of 22 | pass 0/3 · 0 of 22 | pass 0/3 · 0 of 22 |
| `EDITZ` | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 |
| `EVAL` | pass 0/3 · 0 of 28 | pass 0/3 · 0 of 28 | pass 0/3 · 0 of 28 |
| `INSPCT` | pass 0/3 · 0 of 13 | pass 0/3 · 0 to 8 of 13 | pass 0/3 · 0 to 8 of 13 |
| `MOVEX` | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 |
| `READEND` | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 |
| `REDEF` | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 1 to 6 of 24 |
| `ROUNDING` | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 |
| `SIZEERR` | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 |
| `STRNG` | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 |
| `TABSRCH` | pass 0/3 · 0 of 13 | pass 0/3 · 0 of 13 | pass 0/3 · 5 of 13 |
| `UNSTR` | pass 0/3 · 0 of 14 | pass 0/3 · 0 of 14 | pass 0/3 · 0 to 11 of 14 |
| `WRITEFR` | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 |
