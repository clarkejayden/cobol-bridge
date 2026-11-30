# cobol-bridge results: `corpus/probes`

Latest run per model and configuration (repair strategy, prompt variant, harness fixes). A program passes only if the Java output matches GnuCOBOL byte for byte on every generated input.

## Summary

|  | `granite4:tiny-h`<br>fresh repair | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:micro`<br>fresh repair | `granite4:micro`<br>fresh repair | `granite4:micro`<br>fresh repair | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:tiny-h`<br>fresh repair | `granite4:tiny-h`<br>fresh repair | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Pass rate, first try | 0/16 (0%) | 0/16 (0%) | 0/16 (0%) | 0/16 (0%) | 0/16 (0%) | 0/16 (0%) | 0/16 (0%) | 0/16 (0%) | 0/16 (0%) | 0/16 (0%) | 0/16 (0%) | 0/16 (0%) |
| Pass rate, after repair | 0/16 (0%) | 0/16 (0%) | 0/16 (0%) | 0/16 (0%) | 0/16 (0%) | 0/16 (0%) | 0/16 (0%) | 0/16 (0%) | 0/16 (0%) | 0/16 (0%) | 0/16 (0%) | 0/16 (0%) |
| Final attempt compiled | 13/16 (81%) | 12/16 (75%) | 8/16 (50%) | 7/16 (44%) | 7/16 (44%) | 12/16 (75%) | 11/16 (69%) | 10/16 (62%) | 13/16 (81%) | 13/16 (81%) | 13/16 (81%) | 13/16 (81%) |
| Test cases passed (compiled programs) | 8/285 | 8/257 | 0/176 | 0/142 | 0/142 | 0/268 | 0/240 | 0/216 | 0/281 | 0/281 | 0/281 | 0/281 |
| Test cases passed (all generated) | 8/354 (2%) | 8/354 (2%) | 0/354 (0%) | 0/354 (0%) | 0/354 (0%) | 0/354 (0%) | 0/354 (0%) | 0/354 (0%) | 0/354 (0%) | 0/354 (0%) | 0/354 (0%) | 0/354 (0%) |
| Avg attempts | 3.00 | 3.00 | 3.00 | 3.00 | 3.00 | 3.00 | 3.00 | 3.00 | 3.00 | 3.00 | 3.00 | 3.00 |
| Repairs repeating previous code | 14/32 (44%) | 14/32 (44%) | 12/32 (38%) | 12/32 (38%) | 15/32 (47%) | 10/32 (31%) | 11/32 (34%) | 10/32 (31%) | 14/32 (44%) | 12/32 (38%) | 15/32 (47%) | 13/32 (41%) |
| Avg LLM time / program | 87 s | 71 s | 119 s | 126 s | 89 s | 171 s | 87 s | 147 s | 98 s | 99 s | 118 s | 74 s |
| Tokens (whole corpus) | 120,664 | 120,601 | 120,457 | 120,726 | 120,184 | 118,930 | 119,116 | 119,286 | 120,014 | 119,844 | 119,848 | 119,819 |

## Where attempts stopped

Every attempt (first try and repairs) by the stage it reached.

|  | `granite4:tiny-h`<br>fresh repair | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:micro`<br>fresh repair | `granite4:micro`<br>fresh repair | `granite4:micro`<br>fresh repair | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:tiny-h`<br>fresh repair | `granite4:tiny-h`<br>fresh repair | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| wrong output / crash | 37 | 38 | 15 | 14 | 15 | 30 | 29 | 28 | 37 | 36 | 40 | 40 |
| compile error | 11 | 10 | 33 | 34 | 33 | 18 | 19 | 20 | 11 | 12 | 8 | 8 |

## Per program

`PASS (n)`: passed on attempt n. `FAIL k/m`: compiled and ran, k of m cases matched.

|  | `granite4:tiny-h`<br>fresh repair | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:micro`<br>fresh repair | `granite4:micro`<br>fresh repair | `granite4:micro`<br>fresh repair | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:tiny-h`<br>fresh repair | `granite4:tiny-h`<br>fresh repair | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| CTLBRK | FAIL 0/28 | FAIL: compile error | FAIL 0/28 | FAIL: compile error | FAIL: compile error | FAIL 0/28 | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error |
| DISP9 | FAIL 0/23 | FAIL 0/23 | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 |
| DISPS | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 |
| EDITSGN | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL 0/22 | FAIL 0/22 | FAIL 0/22 | FAIL 0/22 | FAIL 0/22 | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error |
| EDITZ | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error |
| EVAL | FAIL 0/28 | FAIL 0/28 | FAIL 0/28 | FAIL: compile error | FAIL: compile error | FAIL 0/28 | FAIL 0/28 | FAIL 0/28 | FAIL 0/28 | FAIL 0/28 | FAIL 0/28 | FAIL 0/28 |
| INSPCT | FAIL 8/13 | FAIL 8/13 | FAIL 0/13 | FAIL 0/13 | FAIL 0/13 | FAIL 0/13 | FAIL 0/13 | FAIL 0/13 | FAIL 0/13 | FAIL 0/13 | FAIL 0/13 | FAIL 0/13 |
| MOVEX | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 |
| READEND | FAIL 0/24 | FAIL 0/24 | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 |
| REDEF | FAIL 0/24 | FAIL 0/24 | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 |
| ROUNDING | FAIL 0/24 | FAIL 0/24 | FAIL: compile error | FAIL: compile error | FAIL 0/24 | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 |
| SIZEERR | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 | FAIL: compile error | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 |
| STRNG | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 |
| TABSRCH | FAIL 0/13 | FAIL 0/13 | FAIL 0/13 | FAIL 0/13 | FAIL 0/13 | FAIL 0/13 | FAIL 0/13 | FAIL 0/13 | FAIL 0/13 | FAIL 0/13 | FAIL 0/13 | FAIL 0/13 |
| UNSTR | FAIL 0/14 | FAIL 0/14 | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL 0/14 | FAIL 0/14 | FAIL 0/14 | FAIL 0/14 |
| WRITEFR | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL: compile error | FAIL 0/24 | FAIL 0/24 | FAIL: compile error | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 |

## Runs

- `20261129T173045Z-granite4-tiny-h`: granite4:tiny-h (fresh repair)
- `20261130T025531Z-granite4-tiny-h-fix-float-hints-imports-prose`: granite4:tiny-h (fresh repair, fixes: float-hints, imports, prose)
- `20261129T120129Z-granite4-micro`: granite4:micro (fresh repair)
- `20261129T150255Z-granite4-micro`: granite4:micro (fresh repair)
- `20261129T180033Z-granite4-micro`: granite4:micro (fresh repair)
- `20261129T231224Z-granite4-micro-fix-float-hints-imports-prose`: granite4:micro (fresh repair, fixes: float-hints, imports, prose)
- `20261130T022521Z-granite4-micro-fix-float-hints-imports-prose`: granite4:micro (fresh repair, fixes: float-hints, imports, prose)
- `20261130T032053Z-granite4-micro-fix-float-hints-imports-prose`: granite4:micro (fresh repair, fixes: float-hints, imports, prose)
- `20261129T112736Z-granite4-tiny-h`: granite4:tiny-h (fresh repair)
- `20261129T142831Z-granite4-tiny-h`: granite4:tiny-h (fresh repair)
- `20261129T214021Z-granite4-tiny-h-fix-float-hints-imports-prose`: granite4:tiny-h (fresh repair, fixes: float-hints, imports, prose)
- `20261130T015906Z-granite4-tiny-h-fix-float-hints-imports-prose`: granite4:tiny-h (fresh repair, fixes: float-hints, imports, prose)

## Repeated runs: corpus/probes

The same configuration run with different seeds. Only the sampling seed changes; programs and test inputs are identical. The first attempt runs at temperature 0, so most of the spread comes from the repair attempts.

| Model, configuration | Seeds | Programs passing | Final attempt compiles | Test cases matched |
|---|---|---|---|---|
| `granite4:micro`, fresh repair | 42, 43, 44 | 0, 0, 0 of 16 | 8, 7, 7 (range 7 to 8) | 0, 0, 0 of 354 |
| `granite4:micro`, fresh repair, fixes: float-hints, imports, prose | 42, 43, 44 | 0, 0, 0 of 16 | 12, 11, 10 (range 10 to 12) | 0, 0, 0 of 354 |
| `granite4:tiny-h`, fresh repair | 42, 43, 44 | 0, 0, 0 of 16 | 13, 13, 13 | 0, 0, 8 (range 0 to 8) of 354 |
| `granite4:tiny-h`, fresh repair, fixes: float-hints, imports, prose | 42, 43, 44 | 0, 0, 0 of 16 | 13, 13, 12 (range 12 to 13) | 0, 0, 8 (range 0 to 8) of 354 |
| `qwen2.5-coder:7b`, fresh repair | 42, 43, 44 | 0, 0, 0 of 16 | 12, 12, 14 (range 12 to 14) | 12, 17, 15 (range 12 to 17) of 354 |

## Per program across seeds: corpus/probes

Each cell: the seeds in which the program passed, then the range of test cases matched by the final attempt across seeds.

| Program | `granite4:micro`<br>fresh repair | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:tiny-h`<br>fresh repair | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose | `qwen2.5-coder:7b`<br>fresh repair |
|---|---|---|---|---|---|
| `CTLBRK` | pass 0/3 · 0 of 28 | pass 0/3 · 0 of 28 | pass 0/3 · 0 of 28 | pass 0/3 · 0 of 28 | pass 0/3 · 0 to 1 of 28 |
| `DISP9` | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 | pass 0/3 · 0 to 1 of 23 |
| `DISPS` | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 |
| `EDITSGN` | pass 0/3 · 0 of 22 | pass 0/3 · 0 of 22 | pass 0/3 · 0 of 22 | pass 0/3 · 0 of 22 | pass 0/3 · 0 of 22 |
| `EDITZ` | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 |
| `EVAL` | pass 0/3 · 0 of 28 | pass 0/3 · 0 of 28 | pass 0/3 · 0 of 28 | pass 0/3 · 0 of 28 | pass 0/3 · 0 of 28 |
| `INSPCT` | pass 0/3 · 0 of 13 | pass 0/3 · 0 of 13 | pass 0/3 · 0 to 8 of 13 | pass 0/3 · 0 to 8 of 13 | pass 0/3 · 0 to 8 of 13 |
| `MOVEX` | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 |
| `READEND` | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 |
| `REDEF` | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 1 to 6 of 24 |
| `ROUNDING` | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 |
| `SIZEERR` | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 |
| `STRNG` | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 |
| `TABSRCH` | pass 0/3 · 0 of 13 | pass 0/3 · 0 of 13 | pass 0/3 · 0 of 13 | pass 0/3 · 0 of 13 | pass 0/3 · 5 of 13 |
| `UNSTR` | pass 0/3 · 0 of 14 | pass 0/3 · 0 of 14 | pass 0/3 · 0 of 14 | pass 0/3 · 0 of 14 | pass 0/3 · 0 to 11 of 14 |
| `WRITEFR` | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 |
