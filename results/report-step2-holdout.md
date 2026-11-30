# cobol-bridge results: `corpus/holdout`

Latest run per model and configuration (repair strategy, prompt variant, harness fixes). A program passes only if the Java output matches GnuCOBOL byte for byte on every generated input.

## Summary

|  | `granite4:tiny-h`<br>fresh repair | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:micro`<br>fresh repair | `granite4:micro`<br>fresh repair | `granite4:micro`<br>fresh repair | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:tiny-h`<br>fresh repair | `granite4:tiny-h`<br>fresh repair | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Pass rate, first try | 0/2 (0%) | 0/2 (0%) | 0/2 (0%) | 0/2 (0%) | 0/2 (0%) | 0/2 (0%) | 0/2 (0%) | 0/2 (0%) | 0/2 (0%) | 0/2 (0%) | 0/2 (0%) | 0/2 (0%) |
| Pass rate, after repair | 0/2 (0%) | 0/2 (0%) | 0/2 (0%) | 0/2 (0%) | 0/2 (0%) | 0/2 (0%) | 0/2 (0%) | 0/2 (0%) | 0/2 (0%) | 0/2 (0%) | 0/2 (0%) | 0/2 (0%) |
| Final attempt compiled | 1/2 (50%) | 1/2 (50%) | 1/2 (50%) | 1/2 (50%) | 1/2 (50%) | 1/2 (50%) | 1/2 (50%) | 1/2 (50%) | 1/2 (50%) | 0/2 (0%) | 0/2 (0%) | 0/2 (0%) |
| Test cases passed (compiled programs) | 7/37 | 7/37 | 7/37 | 0/37 | 0/37 | 0/37 | 0/37 | 0/37 | 0/37 | 0/0 | 0/0 | 0/0 |
| Test cases passed (all generated) | 7/65 (11%) | 7/65 (11%) | 7/65 (11%) | 0/65 (0%) | 0/65 (0%) | 0/65 (0%) | 0/65 (0%) | 0/65 (0%) | 0/65 (0%) | 0/65 (0%) | 0/65 (0%) | 0/65 (0%) |
| Avg attempts | 3.00 | 3.00 | 3.00 | 3.00 | 3.00 | 3.00 | 3.00 | 3.00 | 3.00 | 3.00 | 3.00 | 3.00 |
| Repairs repeating previous code | 2/4 (50%) | 2/4 (50%) | 2/4 (50%) | 1/4 (25%) | 0/4 (0%) | 2/4 (50%) | 0/4 (0%) | 0/4 (0%) | 0/4 (0%) | 2/4 (50%) | 1/4 (25%) | 1/4 (25%) |
| Avg LLM time / program | 182 s | 214 s | 138 s | 225 s | 223 s | 160 s | 285 s | 159 s | 284 s | 178 s | 129 s | 136 s |
| Tokens (whole corpus) | 24,497 | 24,569 | 24,600 | 24,577 | 23,927 | 23,742 | 24,173 | 24,042 | 23,909 | 24,529 | 24,490 | 24,696 |

## Where attempts stopped

Every attempt (first try and repairs) by the stage it reached.

|  | `granite4:tiny-h`<br>fresh repair | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:micro`<br>fresh repair | `granite4:micro`<br>fresh repair | `granite4:micro`<br>fresh repair | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:tiny-h`<br>fresh repair | `granite4:tiny-h`<br>fresh repair | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| wrong output / crash | 1 | 2 | 2 | 1 | 1 | 2 | 1 | 1 | 1 | 0 | 0 | 1 |
| compile error | 1 | 0 | 0 | 3 | 2 | 2 | 3 | 3 | 3 | 1 | 1 | 0 |
| used floating point | 4 | 4 | 4 | 2 | 3 | 2 | 2 | 2 | 2 | 5 | 5 | 5 |

## Per program

`PASS (n)`: passed on attempt n. `FAIL k/m`: compiled and ran, k of m cases matched.

|  | `granite4:tiny-h`<br>fresh repair | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:micro`<br>fresh repair | `granite4:micro`<br>fresh repair | `granite4:micro`<br>fresh repair | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:tiny-h`<br>fresh repair | `granite4:tiny-h`<br>fresh repair | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| INVOICE | FAIL: used floating point | FAIL: used floating point | FAIL: used floating point | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: used floating point | FAIL: used floating point | FAIL: used floating point |
| SHIPPING | FAIL 7/37 | FAIL 7/37 | FAIL 7/37 | FAIL 0/37 | FAIL 0/37 | FAIL 0/37 | FAIL 0/37 | FAIL 0/37 | FAIL 0/37 | FAIL: compile error | FAIL: compile error | FAIL: used floating point |

## Runs

- `20261129T145643Z-granite4-tiny-h`: granite4:tiny-h (fresh repair)
- `20261129T221411Z-granite4-tiny-h-fix-float-hints-imports-prose`: granite4:tiny-h (fresh repair, fixes: float-hints, imports, prose)
- `20261130T031606Z-granite4-tiny-h-fix-float-hints-imports-prose`: granite4:tiny-h (fresh repair, fixes: float-hints, imports, prose)
- `20261129T123409Z-granite4-micro`: granite4:micro (fresh repair)
- `20261129T153735Z-granite4-micro`: granite4:micro (fresh repair)
- `20261129T182517Z-granite4-micro`: granite4:micro (fresh repair)
- `20261130T000007Z-granite4-micro-fix-float-hints-imports-prose`: granite4:micro (fresh repair, fixes: float-hints, imports, prose)
- `20261130T025002Z-granite4-micro-fix-float-hints-imports-prose`: granite4:micro (fresh repair, fixes: float-hints, imports, prose)
- `20261130T040201Z-granite4-micro-fix-float-hints-imports-prose`: granite4:micro (fresh repair, fixes: float-hints, imports, prose)
- `20261129T115528Z-granite4-tiny-h`: granite4:tiny-h (fresh repair)
- `20261129T175611Z-granite4-tiny-h`: granite4:tiny-h (fresh repair)
- `20261130T022043Z-granite4-tiny-h-fix-float-hints-imports-prose`: granite4:tiny-h (fresh repair, fixes: float-hints, imports, prose)

## Repeated runs: corpus/holdout

The same configuration run with different seeds. Only the sampling seed changes; programs and test inputs are identical. The first attempt runs at temperature 0, so most of the spread comes from the repair attempts.

| Model, configuration | Seeds | Programs passing | Final attempt compiles | Test cases matched |
|---|---|---|---|---|
| `granite4:micro`, fresh repair | 42, 43, 44 | 0, 0, 0 of 2 | 1, 1, 1 | 0, 0, 0 of 65 |
| `granite4:micro`, fresh repair, fixes: float-hints, imports, prose | 42, 43, 44 | 0, 0, 0 of 2 | 1, 1, 1 | 0, 0, 0 of 65 |
| `granite4:tiny-h`, fresh repair | 42, 43, 44 | 0, 0, 0 of 2 | 0, 1, 0 (range 0 to 1) | 0, 7, 0 (range 0 to 7) of 65 |
| `granite4:tiny-h`, fresh repair, fixes: float-hints, imports, prose | 42, 43, 44 | 0, 0, 0 of 2 | 1, 0, 1 (range 0 to 1) | 7, 0, 7 (range 0 to 7) of 65 |
| `qwen2.5-coder:7b`, fresh repair | 42, 43, 44 | 0, 0, 0 of 2 | 2, 2, 2 | 9, 16, 11 (range 9 to 16) of 65 |

## Per program across seeds: corpus/holdout

Each cell: the seeds in which the program passed, then the range of test cases matched by the final attempt across seeds.

| Program | `granite4:micro`<br>fresh repair | `granite4:micro`<br>fresh repair, fixes: float-hints, imports, prose | `granite4:tiny-h`<br>fresh repair | `granite4:tiny-h`<br>fresh repair, fixes: float-hints, imports, prose | `qwen2.5-coder:7b`<br>fresh repair |
|---|---|---|---|---|---|
| `INVOICE` | pass 0/3 · 0 of 28 | pass 0/3 · 0 of 28 | pass 0/3 · 0 of 28 | pass 0/3 · 0 of 28 | pass 0/3 · 0 of 28 |
| `SHIPPING` | pass 0/3 · 0 of 37 | pass 0/3 · 0 of 37 | pass 0/3 · 0 to 7 of 37 | pass 0/3 · 0 to 7 of 37 | pass 0/3 · 9 to 16 of 37 |
