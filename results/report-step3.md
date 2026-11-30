# cobol-bridge results

Latest run per model and configuration (repair strategy, prompt variant, harness fixes). A program passes only if the Java output matches GnuCOBOL byte for byte on every generated input.

## Summary

|  | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose, focused feedback | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose, focused feedback | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose, focused feedback | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose, focused feedback | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose, focused feedback | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose, focused feedback |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Pass rate, first try | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) |
| Pass rate, after repair | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) |
| Final attempt compiled | 5/10 (50%) | 5/10 (50%) | 7/10 (70%) | 7/10 (70%) | 7/10 (70%) | 6/10 (60%) | 7/10 (70%) | 6/10 (60%) | 5/10 (50%) | 5/10 (50%) | 6/10 (60%) | 6/10 (60%) |
| Test cases passed (compiled programs) | 20/131 | 20/131 | 19/190 | 16/190 | 13/186 | 13/163 | 13/186 | 13/163 | 7/116 | 7/116 | 6/153 | 6/153 |
| Test cases passed (all generated) | 20/271 (7%) | 20/271 (7%) | 19/271 (7%) | 16/271 (6%) | 13/271 (5%) | 13/271 (5%) | 13/271 (5%) | 13/271 (5%) | 7/271 (3%) | 7/271 (3%) | 6/271 (2%) | 6/271 (2%) |
| Avg attempts | 3.00 | 3.00 | 3.00 | 3.00 | 3.00 | 3.00 | 3.00 | 3.00 | 3.00 | 3.00 | 3.00 | 3.00 |
| Repairs repeating previous code | 6/20 (30%) | 7/20 (35%) | 6/20 (30%) | 6/20 (30%) | 10/20 (50%) | 10/20 (50%) | 9/20 (45%) | 7/20 (35%) | 9/20 (45%) | 8/20 (40%) | 11/20 (55%) | 11/20 (55%) |
| Avg LLM time / program | 146 s | 153 s | 289 s | 217 s | 159 s | 173 s | 165 s | 163 s | 299 s | 302 s | 92 s | 178 s |
| Tokens (whole corpus) | 111,258 | 111,654 | 111,883 | 111,255 | 106,054 | 106,309 | 106,252 | 106,422 | 110,979 | 111,507 | 106,129 | 106,223 |

## Where attempts stopped

Every attempt (first try and repairs) by the stage it reached.

|  | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose, focused feedback | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose, focused feedback | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose, focused feedback | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose, focused feedback | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose, focused feedback | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose, focused feedback |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| wrong output / crash | 11 | 11 | 16 | 16 | 18 | 17 | 18 | 17 | 12 | 12 | 16 | 16 |
| compile error | 18 | 18 | 13 | 13 | 8 | 9 | 8 | 9 | 17 | 17 | 8 | 8 |
| used floating point | 1 | 1 | 1 | 1 | 4 | 4 | 4 | 4 | 1 | 1 | 6 | 6 |

## Per program

`PASS (n)`: passed on attempt n. `FAIL k/m`: compiled and ran, k of m cases matched.

|  | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose, focused feedback | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose, focused feedback | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose, focused feedback | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose, focused feedback | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose, focused feedback | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose, focused feedback |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| CSVSPLIT | FAIL: compile error | FAIL: compile error | FAIL 0/18 | FAIL 0/18 | FAIL 0/18 | FAIL 0/18 | FAIL 0/18 | FAIL 0/18 | FAIL 0/18 | FAIL 0/18 | FAIL 0/18 | FAIL 0/18 |
| CURRENCY | FAIL 13/33 | FAIL 13/33 | FAIL 13/33 | FAIL 13/33 | FAIL 7/33 | FAIL 7/33 | FAIL 7/33 | FAIL 7/33 | FAIL: compile error | FAIL: compile error | FAIL: used floating point | FAIL: used floating point |
| GRADE | FAIL: compile error | FAIL: compile error | FAIL 1/41 | FAIL 1/41 | FAIL 1/41 | FAIL 1/41 | FAIL 1/41 | FAIL 1/41 | FAIL: compile error | FAIL: compile error | FAIL 1/41 | FAIL 1/41 |
| INTEREST | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 | FAIL: compile error | FAIL 0/23 | FAIL: compile error | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 | FAIL 0/23 |
| INVENTORY | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error |
| LEDGER | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 |
| LOAN | FAIL 5/23 | FAIL 5/23 | FAIL 5/23 | FAIL 0/23 | FAIL 5/23 | FAIL 5/23 | FAIL 5/23 | FAIL 5/23 | FAIL 5/23 | FAIL 5/23 | FAIL 5/23 | FAIL 5/23 |
| NAMES | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL: compile error | FAIL: compile error | FAIL 0/24 | FAIL 0/24 |
| PAYROLL | FAIL 2/28 | FAIL 2/28 | FAIL 0/28 | FAIL 2/28 | FAIL: used floating point | FAIL: used floating point | FAIL: used floating point | FAIL: used floating point | FAIL 2/28 | FAIL 2/28 | FAIL: used floating point | FAIL: used floating point |
| SALESTAX | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error |

## Runs

- `20261130T013352Z-granite4-micro-fix-float-hints-imports-prose`: granite4:micro (fresh repair, fixes: float-hints, imports, prose)
- `20261130T113216Z-granite4-micro-fix-float-hints-imports-prose-fb-focused`: granite4:micro (fresh repair, fixes: float-hints, imports, prose, focused feedback)
- `20261130T071524Z-granite4-micro-fix-float-hints-imports-prose-fb-focused`: granite4:micro (fresh repair, fixes: float-hints, imports, prose, focused feedback)
- `20261130T004008Z-granite4-micro-fix-float-hints-imports-prose`: granite4:micro (fresh repair, fixes: float-hints, imports, prose)
- `20261129T211223Z-granite4-tiny-h-fix-float-hints-imports-prose`: granite4:tiny-h (fresh repair, fixes: float-hints, imports, prose)
- `20261130T000950Z-granite4-tiny-h-fix-float-hints-imports-prose`: granite4:tiny-h (fresh repair, fixes: float-hints, imports, prose)
- `20261130T052634Z-granite4-tiny-h-fix-float-hints-imports-prose-fb-focused`: granite4:tiny-h (fresh repair, fixes: float-hints, imports, prose, focused feedback)
- `20261130T064650Z-granite4-tiny-h-fix-float-hints-imports-prose-fb-focused`: granite4:tiny-h (fresh repair, fixes: float-hints, imports, prose, focused feedback)
- `20261129T222133Z-granite4-micro-fix-float-hints-imports-prose`: granite4:micro (fresh repair, fixes: float-hints, imports, prose)
- `20261130T055524Z-granite4-micro-fix-float-hints-imports-prose-fb-focused`: granite4:micro (fresh repair, fixes: float-hints, imports, prose, focused feedback)
- `20261130T011732Z-granite4-tiny-h-fix-float-hints-imports-prose`: granite4:tiny-h (fresh repair, fixes: float-hints, imports, prose)
- `20261130T080454Z-granite4-tiny-h-fix-float-hints-imports-prose-fb-focused`: granite4:tiny-h (fresh repair, fixes: float-hints, imports, prose, focused feedback)

## Repeated runs: corpus

The same configuration run with different seeds. Only the sampling seed changes; programs and test inputs are identical. The first attempt runs at temperature 0, so most of the spread comes from the repair attempts.

| Model, configuration | Seeds | Programs passing | Final attempt compiles | Test cases matched |
|---|---|---|---|---|
| `granite4:micro`, fresh repair | 42, 43, 44 | 0, 0, 0 of 10 | 4, 8, 4 (range 4 to 8) | 13, 32, 29 (range 13 to 32) of 271 |
| `granite4:micro`, fresh repair, fixes: float-hints, imports, prose, focused feedback | 42, 43, 44 | 0, 0, 0 of 10 | 5, 7, 5 (range 5 to 7) | 7, 19, 20 (range 7 to 20) of 271 |
| `granite4:micro`, fresh repair, fixes: float-hints, imports, prose | 42, 43, 44 | 0, 0, 0 of 10 | 5, 7, 5 (range 5 to 7) | 7, 16, 20 (range 7 to 20) of 271 |
| `granite4:tiny-h`, fresh repair | 42, 43, 44 | 0, 0, 0 of 10 | 6, 5, 6 (range 5 to 6) | 6, 6, 6 of 271 |
| `granite4:tiny-h`, fresh repair, fixes: float-hints, imports, prose, focused feedback | 42, 43, 44 | 0, 0, 0 of 10 | 7, 6, 6 (range 6 to 7) | 13, 13, 6 (range 6 to 13) of 271 |
| `granite4:tiny-h`, fresh repair, fixes: float-hints, imports, prose | 42, 43, 44 | 0, 0, 0 of 10 | 7, 6, 6 (range 6 to 7) | 13, 13, 6 (range 6 to 13) of 271 |
| `qwen2.5-coder:7b`, fresh repair | 42, 43, 44 | 0, 0, 0 of 10 | 9, 9, 10 (range 9 to 10) | 21, 28, 34 (range 21 to 34) of 271 |

## Per program across seeds: corpus

Each cell: the seeds in which the program passed, then the range of test cases matched by the final attempt across seeds.

| Program | `granite4:micro`<br>fresh repair | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose, focused feedback | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:tiny-h`<br>fresh repair | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose, focused feedback | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose | `qwen2.5-coder:7b`<br>fresh repair |
|---|---|---|---|---|---|---|---|
| `CSVSPLIT` | pass 0/3 · 0 of 18 | pass 0/3 · 0 of 18 | pass 0/3 · 0 of 18 | pass 0/3 · 0 of 18 | pass 0/3 · 0 of 18 | pass 0/3 · 0 of 18 | pass 0/3 · 0 to 1 of 18 |
| `CURRENCY` | pass 0/3 · 0 to 13 of 33 | pass 0/3 · 0 to 13 of 33 | pass 0/3 · 0 to 13 of 33 | pass 0/3 · 0 of 33 | pass 0/3 · 0 to 7 of 33 | pass 0/3 · 0 to 7 of 33 | pass 0/3 · 0 to 7 of 33 |
| `GRADE` | pass 0/3 · 0 to 1 of 41 | pass 0/3 · 0 to 1 of 41 | pass 0/3 · 0 to 1 of 41 | pass 0/3 · 1 of 41 | pass 0/3 · 1 of 41 | pass 0/3 · 1 of 41 | pass 0/3 · 1 of 41 |
| `INTEREST` | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 |
| `INVENTORY` | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 |
| `LEDGER` | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 |
| `LOAN` | pass 0/3 · 0 to 5 of 23 | pass 0/3 · 5 of 23 | pass 0/3 · 0 to 5 of 23 | pass 0/3 · 5 of 23 | pass 0/3 · 5 of 23 | pass 0/3 · 5 of 23 | pass 0/3 · 5 of 23 |
| `NAMES` | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 |
| `PAYROLL` | pass 0/3 · 0 to 2 of 28 | pass 0/3 · 0 to 2 of 28 | pass 0/3 · 2 of 28 | pass 0/3 · 0 of 28 | pass 0/3 · 0 of 28 | pass 0/3 · 0 of 28 | pass 0/3 · 3 to 10 of 28 |
| `SALESTAX` | pass 0/3 · 11 of 33 | pass 0/3 · 0 of 33 | pass 0/3 · 0 of 33 | pass 0/3 · 0 of 33 | pass 0/3 · 0 of 33 | pass 0/3 · 0 of 33 | pass 0/3 · 11 of 33 |
