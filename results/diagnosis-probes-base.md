# Every error: corpus/probes, base prompt, 9 runs

432 attempts re-run; 0 reached a different stage than when recorded (timeouts are the only expected source).

## Every error, by category

Failed attempts showing each category, with total occurrences in brackets (javac errors, floating-point lines, failing cases or differing output lines).

|  | `granite4:micro` | `granite4:tiny-h` | `qwen2.5-coder:7b` |
|---|---|---|---|
| used floating point |  |  | 8 (11) |
| compile: missing import | 57 (426) | 17 (26) | 11 (14) |
| compile: undeclared or out-of-scope variable | 3 (4) |  | 1 (2) |
| compile: method that does not exist (invented or wrong type) | 5 (14) | 2 (2) | 6 (13) |
| compile: type error | 40 (65) | 23 (83) | 4 (4) |
| compile: malformed Java | 2 (6) |  |  |
| compile: other |  |  | 1 (1) |
| runtime exception | 20 (441) | 47 (769) | 25 (284) |
| timeout |  | 2 (4) |  |
| output: lines missing or extra | 4 (112) | 24 (150) | 13 (108) |
| output: spacing / field width | 10 (46) | 14 (626) | 45 (479) |
| output: leading zeros or sign wrong | 4 (92) | 34 (588) | 44 (811) |
| output: same digits, decimal point or grouping wrong | 12 (222) | 39 (1356) | 73 (2744) |
| output: wrong numeric value | 11 (432) | 36 (1109) | 76 (901) |
| output: wrong text | 22 (596) | 62 (855) | 61 (791) |
| **failed attempts** | 144 | 144 | 144 |

## Wrong output lines, by the COBOL item that printed them

The kind of item covering the first wrong column of each differing line, traced from the DISPLAY or WRITE layout.

|  | `granite4:micro` | `granite4:tiny-h` | `qwen2.5-coder:7b` |
|---|---|---|---|
| edited (Z , .) | 284 | 662 | 2154 |
| alphanumeric | 52 | 1162 | 933 |
| unedited numeric | 100 | 978 | 921 |
| literal (wrong message or branch) | 490 | 646 | 276 |
| edited, with sign | 396 |  | 924 |
| unedited numeric, decimal |  | 414 | 364 |
| unedited numeric, signed, decimal |  | 504 |  |
| line missing | 112 | 150 | 36 |
| edited, currency | 66 |  | 154 |
| unedited numeric, signed |  | 168 |  |
| line extra |  |  | 72 |

## What each repair did to the error it was shown

|  | `granite4:micro` | `granite4:tiny-h` | `qwen2.5-coder:7b` |
|---|---|---|---|
| target gone | 27 | 20 | 24 |
| target reduced | 13 | 5 | 11 |
| target stayed | 14 | 30 | 23 |
| identical code returned | 39 | 40 | 31 |
| failed at an earlier stage | 3 | 1 | 7 |
| **repairs** | 96 | 96 | 96 |
