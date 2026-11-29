# cobol-bridge results

Latest run per model and configuration (repair strategy, prompt variant). A program passes only if the Java output matches GnuCOBOL byte for byte on every generated input.

## Summary

|  | `qwen2.5-coder:7b`<br>fresh repair, examples prompt | `qwen2.5-coder:7b`<br>fresh repair | `granite4:micro`<br>fresh repair | `qwen2.5-coder:7b`<br>fresh repair, helpers prompt | `granite4:tiny-h`<br>fresh repair | `granite4:tiny-h`<br>fresh repair, examples prompt | `granite4:tiny-h`<br>fresh repair, helpers prompt | `granite4:micro`<br>replay repair |
|---|---|---|---|---|---|---|---|---|
| Pass rate, first try | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) |
| Pass rate, after repair | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) | 0/10 (0%) |
| Final attempt compiled | 9/10 (90%) | 10/10 (100%) | 4/10 (40%) | 9/10 (90%) | 6/10 (60%) | 3/10 (30%) | 5/10 (50%) | 3/10 (30%) |
| Test cases passed (compiled programs) | 35/247 | 34/271 | 29/113 | 26/243 | 6/153 | 6/82 | 6/129 | 0/66 |
| Test cases passed (all generated) | 35/271 (13%) | 34/271 (13%) | 29/271 (11%) | 26/271 (10%) | 6/271 (2%) | 6/271 (2%) | 6/271 (2%) | 0/271 (0%) |
| Avg attempts | 3.00 | 3.00 | 3.00 | 3.00 | 3.00 | 3.00 | 3.00 | 3.00 |
| Repairs repeating previous code | 4/20 (20%) | 6/20 (30%) | 6/20 (30%) | 9/20 (45%) | 9/20 (45%) | 6/20 (30%) | 8/20 (40%) | 15/20 (75%) |
| Avg LLM time / program | 731 s | 511 s | 175 s | 637 s | 91 s | 244 s | 167 s | 291 s |
| Tokens (whole corpus) | 142,440 | 134,182 | 112,286 | 145,276 | 105,646 | 134,679 | 137,412 | 113,236 |

## Where attempts stopped

Every attempt (first try and repairs) by the stage it reached.

|  | `qwen2.5-coder:7b`<br>fresh repair, examples prompt | `qwen2.5-coder:7b`<br>fresh repair | `granite4:micro`<br>fresh repair | `qwen2.5-coder:7b`<br>fresh repair, helpers prompt | `granite4:tiny-h`<br>fresh repair | `granite4:tiny-h`<br>fresh repair, examples prompt | `granite4:tiny-h`<br>fresh repair, helpers prompt | `granite4:micro`<br>replay repair |
|---|---|---|---|---|---|---|---|---|
| wrong output / crash | 27 | 27 | 8 | 26 | 14 | 7 | 9 | 6 |
| compile error | 3 | 3 | 19 | 4 | 10 | 14 | 14 | 21 |
| used floating point | 0 | 0 | 3 | 0 | 6 | 9 | 6 | 3 |
| no code | 0 | 0 | 0 | 0 | 0 | 0 | 1 | 0 |

## Per program

`PASS (n)`: passed on attempt n. `FAIL k/m`: compiled and ran, k of m cases matched.

|  | `qwen2.5-coder:7b`<br>fresh repair, examples prompt | `qwen2.5-coder:7b`<br>fresh repair | `granite4:micro`<br>fresh repair | `qwen2.5-coder:7b`<br>fresh repair, helpers prompt | `granite4:tiny-h`<br>fresh repair | `granite4:tiny-h`<br>fresh repair, examples prompt | `granite4:tiny-h`<br>fresh repair, helpers prompt | `granite4:micro`<br>replay repair |
|---|---|---|---|---|---|---|---|---|
| CSVSPLIT | FAIL 0/18 | FAIL 0/18 | FAIL: compile error | FAIL 0/18 | FAIL 0/18 | FAIL 0/18 | FAIL 0/18 | FAIL 0/18 |
| CURRENCY | FAIL 7/33 | FAIL 7/33 | FAIL 13/33 | FAIL 7/33 | FAIL: used floating point | FAIL: used floating point | FAIL: used floating point | FAIL: compile error |
| GRADE | FAIL 2/41 | FAIL 1/41 | FAIL: compile error | FAIL 1/41 | FAIL 1/41 | FAIL 1/41 | FAIL 1/41 | FAIL: compile error |
| INTEREST | FAIL 0/23 | FAIL 0/23 | FAIL: compile error | FAIL 0/23 | FAIL 0/23 | FAIL: compile error | FAIL 0/23 | FAIL: compile error |
| INVENTORY | FAIL: compile error | FAIL 0/24 | FAIL: compile error | FAIL 0/24 | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error |
| LEDGER | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL 0/24 | FAIL: compile error | FAIL: compile error | FAIL 0/24 |
| LOAN | FAIL 5/23 | FAIL 5/23 | FAIL 5/23 | FAIL 5/23 | FAIL 5/23 | FAIL 5/23 | FAIL 5/23 | FAIL: compile error |
| NAMES | FAIL 0/24 | FAIL 0/24 | FAIL: compile error | FAIL 0/24 | FAIL 0/24 | FAIL: compile error | FAIL 0/24 | FAIL 0/24 |
| PAYROLL | FAIL 10/28 | FAIL 10/28 | FAIL: used floating point | FAIL: compile error | FAIL: used floating point | FAIL: used floating point | FAIL: used floating point | FAIL: used floating point |
| SALESTAX | FAIL 11/33 | FAIL 11/33 | FAIL 11/33 | FAIL 13/33 | FAIL: compile error | FAIL: used floating point | FAIL: compile error | FAIL: compile error |

## Runs

- `20261127T040831Z-qwen2.5-coder-7b-examples`: qwen2.5-coder:7b (fresh repair, examples prompt)
- `20261129T100004Z-qwen2.5-coder-7b`: qwen2.5-coder:7b (fresh repair)
- `20261129T093009Z-granite4-micro`: granite4:micro (fresh repair)
- `20261127T072558Z-qwen2.5-coder-7b-helpers`: qwen2.5-coder:7b (fresh repair, helpers prompt)
- `20261129T091359Z-granite4-tiny-h`: granite4:tiny-h (fresh repair)
- `20261127T061232Z-granite4-tiny-h-examples`: granite4:tiny-h (fresh repair, examples prompt)
- `20261128T211004Z-granite4-tiny-h-helpers`: granite4:tiny-h (fresh repair, helpers prompt)
- `20261126T024358Z-granite4-micro`: granite4:micro (replay repair)

## Repeated runs: corpus

The same configuration run with different seeds. Only the sampling seed changes; programs and test inputs are identical. The first attempt runs at temperature 0, so most of the spread comes from the repair attempts.

| Model, configuration | Seeds | Programs passing | Final attempt compiles | Test cases matched |
|---|---|---|---|---|
| `granite4:micro`, fresh repair | 42, 43, 44 | 0, 0, 0 of 10 | 4, 8, 4 (range 4 to 8) | 13, 32, 29 (range 13 to 32) of 271 |
| `granite4:tiny-h`, fresh repair | 42, 43, 44 | 0, 0, 0 of 10 | 6, 5, 6 (range 5 to 6) | 6, 6, 6 of 271 |
| `qwen2.5-coder:7b`, fresh repair | 42, 43, 44 | 0, 0, 0 of 10 | 9, 9, 10 (range 9 to 10) | 21, 28, 34 (range 21 to 34) of 271 |

## Per program across seeds: corpus

Each cell: the seeds in which the program passed, then the range of test cases matched by the final attempt across seeds.

| Program | `granite4:micro`<br>fresh repair | `granite4:tiny-h`<br>fresh repair | `qwen2.5-coder:7b`<br>fresh repair |
|---|---|---|---|
| `CSVSPLIT` | pass 0/3 · 0 of 18 | pass 0/3 · 0 of 18 | pass 0/3 · 0 to 1 of 18 |
| `CURRENCY` | pass 0/3 · 0 to 13 of 33 | pass 0/3 · 0 of 33 | pass 0/3 · 0 to 7 of 33 |
| `GRADE` | pass 0/3 · 0 to 1 of 41 | pass 0/3 · 1 of 41 | pass 0/3 · 1 of 41 |
| `INTEREST` | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 | pass 0/3 · 0 of 23 |
| `INVENTORY` | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 |
| `LEDGER` | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 |
| `LOAN` | pass 0/3 · 0 to 5 of 23 | pass 0/3 · 5 of 23 | pass 0/3 · 5 of 23 |
| `NAMES` | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 | pass 0/3 · 0 of 24 |
| `PAYROLL` | pass 0/3 · 0 to 2 of 28 | pass 0/3 · 0 of 28 | pass 0/3 · 3 to 10 of 28 |
| `SALESTAX` | pass 0/3 · 11 of 33 | pass 0/3 · 0 of 33 | pass 0/3 · 11 of 33 |
