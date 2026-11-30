# Every error: corpus/holdout, base prompt, fixes: float-hints, imports, prose, focused feedback, 6 runs

36 attempts re-run; 0 reached a different stage than when recorded (timeouts are the only expected source).

## Every error, by category

Failed attempts showing each category, with total occurrences in brackets (javac errors, floating-point lines, failing cases or differing output lines).

|  | `granite4:micro` | `granite4:tiny-h` |
|---|---|---|
| used floating point | 6 (15) | 12 (18) |
| compile: undeclared or out-of-scope variable | 6 (36) |  |
| compile: method that does not exist (invented or wrong type) | 5 (5) |  |
| compile: type error | 9 (12) |  |
| runtime exception | 3 (111) |  |
| output: lines missing or extra |  | 6 (204) |
| output: wrong numeric value |  | 6 (96) |
| output: wrong text |  | 6 (168) |
| **failed attempts** | 18 | 18 |

## Wrong output lines, by the COBOL item that printed them

The kind of item covering the first wrong column of each differing line, traced from the DISPLAY or WRITE layout.

|  | `granite4:micro` | `granite4:tiny-h` |
|---|---|---|
| line missing |  | 150 |
| literal (wrong message or branch) |  | 126 |
| line extra |  | 54 |
| alphanumeric |  | 54 |
| edited, currency |  | 42 |
| edited (Z , .) |  | 42 |

## What each repair did to the error it was shown

|  | `granite4:micro` | `granite4:tiny-h` |
|---|---|---|
| target gone | 10 | 3 |
| target reduced |  | 3 |
| target stayed | 2 | 1 |
| identical code returned |  | 5 |
| failed at an earlier stage |  |  |
| **repairs** | 12 | 12 |
