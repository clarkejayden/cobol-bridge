# Every error: corpus/holdout, base prompt, 9 runs

54 attempts re-run; 0 reached a different stage than when recorded (timeouts are the only expected source).

## Every error, by category

Failed attempts showing each category, with total occurrences in brackets (javac errors, floating-point lines, failing cases or differing output lines).

|  | `granite4:micro` | `granite4:tiny-h` | `qwen2.5-coder:7b` |
|---|---|---|---|
| used floating point | 7 (17) | 14 (40) |  |
| compile: missing import | 4 (121) | 3 (3) |  |
| compile: undeclared or out-of-scope variable | 6 (36) |  |  |
| compile: method that does not exist (invented or wrong type) | 6 (6) |  |  |
| compile: type error | 3 (3) |  |  |
| runtime exception | 4 (148) |  | 9 (243) |
| output: lines missing or extra |  | 1 (34) | 9 (233) |
| output: spacing / field width |  |  | 9 (40) |
| output: leading zeros or sign wrong |  |  | 9 (24) |
| output: same digits, decimal point or grouping wrong |  |  | 14 (47) |
| output: wrong numeric value |  | 1 (16) | 9 (270) |
| output: wrong text |  | 1 (28) | 9 (129) |
| **failed attempts** | 18 | 18 | 18 |

## Wrong output lines, by the COBOL item that printed them

The kind of item covering the first wrong column of each differing line, traced from the DISPLAY or WRITE layout.

|  | `granite4:micro` | `granite4:tiny-h` | `qwen2.5-coder:7b` |
|---|---|---|---|
| literal (wrong message or branch) |  | 21 | 129 |
| edited (Z , .) |  | 7 | 140 |
| line missing |  | 25 | 119 |
| line extra |  | 9 | 114 |
| alphanumeric |  | 9 | 104 |
| edited, currency |  | 7 | 104 |
| unedited numeric |  |  | 24 |
| edited, with sign |  |  | 9 |

## What each repair did to the error it was shown

|  | `granite4:micro` | `granite4:tiny-h` | `qwen2.5-coder:7b` |
|---|---|---|---|
| target gone | 8 | 4 | 3 |
| target reduced |  |  | 2 |
| target stayed | 1 | 3 | 4 |
| identical code returned | 3 | 5 | 3 |
| failed at an earlier stage |  |  |  |
| **repairs** | 12 | 12 | 12 |
