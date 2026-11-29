# Every error: corpus, base prompt, 9 runs

270 attempts re-run; 0 reached a different stage than when recorded (timeouts are the only expected source).

## Every error, by category

Failed attempts showing each category, with total occurrences in brackets (javac errors, floating-point lines, failing cases or differing output lines).

|  | `granite4:micro` | `granite4:tiny-h` | `qwen2.5-coder:7b` |
|---|---|---|---|
| used floating point | 5 (30) | 18 (90) |  |
| compile: missing import | 23 (340) | 13 (13) |  |
| compile: undeclared or out-of-scope variable |  | 18 (27) | 11 (35) |
| compile: method that does not exist (invented or wrong type) | 9 (14) | 9 (18) |  |
| compile: type error | 29 (52) | 16 (138) | 4 (9) |
| compile: malformed Java | 1 (1) |  | 1 (17) |
| runtime exception | 13 (288) | 9 (177) | 14 (264) |
| output: lines missing or extra | 8 (411666) | 20 (1208) | 12 (4467) |
| output: spacing / field width | 14 (331) | 18 (243) | 56 (887) |
| output: leading zeros or sign wrong | 5 (81) | 24 (597) | 41 (464) |
| output: same digits, decimal point or grouping wrong | 13 (295) | 2 (4) | 43 (1573) |
| output: wrong numeric value | 19 (3839) | 17 (5366) | 66 (12457) |
| output: wrong text | 13 (215) | 29 (1391) | 42 (1375) |
| **failed attempts** | 90 | 90 | 90 |

## Wrong output lines, by the COBOL item that printed them

The kind of item covering the first wrong column of each differing line, traced from the DISPLAY or WRITE layout.

|  | `granite4:micro` | `granite4:tiny-h` | `qwen2.5-coder:7b` |
|---|---|---|---|
| line extra | 411592 | 36 | 2 |
| edited (Z , .) | 4355 | 5286 | 13668 |
| line missing | 74 | 1172 | 4465 |
| unedited numeric | 5 | 864 | 783 |
| alphanumeric | 110 | 918 | 492 |
| edited, with sign | 72 |  | 1314 |
| literal (wrong message or branch) | 219 | 533 | 355 |
| unedited numeric, signed, decimal |  |  | 144 |

## What each repair did to the error it was shown

|  | `granite4:micro` | `granite4:tiny-h` | `qwen2.5-coder:7b` |
|---|---|---|---|
| target gone | 18 | 13 | 13 |
| target reduced | 4 |  | 11 |
| target stayed | 14 | 16 | 12 |
| identical code returned | 24 | 31 | 23 |
| failed at an earlier stage |  |  | 1 |
| **repairs** | 60 | 60 | 60 |
