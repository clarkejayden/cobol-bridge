# cobol-bridge results: `corpus/batch`

Latest run per model and configuration (repair strategy, prompt variant). A program passes only if the Java output matches GnuCOBOL byte for byte on every generated input.

## Summary

|  | `granite4:micro`<br>fresh repair | `granite4:tiny-h`<br>fresh repair | `granite4:tiny-h`<br>fresh repair, helpers prompt | `qwen2.5-coder:7b`<br>fresh repair | `qwen2.5-coder:7b`<br>fresh repair, helpers prompt |
|---|---|---|---|---|---|
| Pass rate, first try | 0/4 (0%) | 0/4 (0%) | 0/4 (0%) | 0/4 (0%) | 0/4 (0%) |
| Pass rate, after repair | 0/4 (0%) | 0/4 (0%) | 0/4 (0%) | 0/4 (0%) | 0/4 (0%) |
| Final attempt compiled | 0/4 (0%) | 0/4 (0%) | 1/4 (25%) | 3/4 (75%) | 2/4 (50%) |
| Test cases passed (compiled programs) | 0/0 | 0/0 | 0/31 | 0/90 | 0/59 |
| Test cases passed (all generated) | n/a | n/a | n/a | n/a | n/a |
| Avg attempts | 3.00 | 3.00 | 3.00 | 3.00 | 3.00 |
| Repairs repeating previous code | 4/8 (50%) | 2/8 (25%) | 2/8 (25%) | 2/8 (25%) | 2/8 (25%) |
| Avg LLM time / program | 319 s | 204 s | 337 s | 515 s | 307 s |
| Tokens (whole corpus) | 54,519 | 50,832 | 72,457 | 60,885 | 64,192 |

## Where attempts stopped

Every attempt (first try and repairs) by the stage it reached.

|  | `granite4:micro`<br>fresh repair | `granite4:tiny-h`<br>fresh repair | `granite4:tiny-h`<br>fresh repair, helpers prompt | `qwen2.5-coder:7b`<br>fresh repair | `qwen2.5-coder:7b`<br>fresh repair, helpers prompt |
|---|---|---|---|---|---|
| wrong output / crash | 0 | 0 | 2 | 8 | 5 |
| compile error | 9 | 9 | 7 | 4 | 7 |
| used floating point | 3 | 3 | 3 | 0 | 0 |

## Per program

`PASS (n)`: passed on attempt n. `FAIL k/m`: compiled and ran, k of m cases matched.

|  | `granite4:micro`<br>fresh repair | `granite4:tiny-h`<br>fresh repair | `granite4:tiny-h`<br>fresh repair, helpers prompt | `qwen2.5-coder:7b`<br>fresh repair | `qwen2.5-coder:7b`<br>fresh repair, helpers prompt |
|---|---|---|---|---|---|
| HEADCNT | FAIL: compile error | FAIL: compile error | FAIL: used floating point | FAIL 0/31 | FAIL 0/31 |
| PAYRUN | FAIL: used floating point | FAIL: used floating point | FAIL 0/31 | FAIL 0/31 | FAIL: compile error |
| SALESRPT | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL: compile error |
| TXNSPLIT | FAIL: compile error | FAIL: compile error | FAIL: compile error | FAIL 0/28 | FAIL 0/28 |

## Runs

- `20261128T215641Z-granite4-micro`: granite4:micro (fresh repair)
- `20261128T221808Z-granite4-tiny-h`: granite4:tiny-h (fresh repair)
- `20261128T223201Z-granite4-tiny-h-helpers`: granite4:tiny-h (fresh repair, helpers prompt)
- `20261128T225451Z-qwen2.5-coder-7b`: qwen2.5-coder:7b (fresh repair)
- `20261128T232948Z-qwen2.5-coder-7b-helpers`: qwen2.5-coder:7b (fresh repair, helpers prompt)
