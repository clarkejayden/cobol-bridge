# Every error: corpus, base prompt, fixes: float-hints, imports, prose, 6 runs

180 attempts re-run; 0 reached a different stage than when recorded (timeouts are the only expected source).

## Every error, by category

Failed attempts showing each category, with total occurrences in brackets (javac errors, floating-point lines, failing cases or differing output lines).

|  | `granite4:micro` | `granite4:tiny-h` |
|---|---|---|
| used floating point | 3 (18) | 14 (62) |
| compile: undeclared or out-of-scope variable |  | 18 (27) |
| compile: method that does not exist (invented or wrong type) | 11 (16) | 9 (18) |
| compile: type error | 33 (64) | 16 (159) |
| compile: malformed Java | 7 (115) |  |
| runtime exception | 13 (288) | 12 (249) |
| output: lines missing or extra | 18 (1235146) | 24 (1462) |
| output: spacing / field width | 15 (395) | 22 (323) |
| output: leading zeros or sign wrong | 11 (87) | 27 (600) |
| output: same digits, decimal point or grouping wrong | 10 (266) | 6 (92) |
| output: wrong numeric value | 26 (11368) | 24 (7942) |
| output: wrong text | 18 (566) | 29 (1391) |
| **failed attempts** | 90 | 90 |

## Wrong output lines, by the COBOL item that printed them

The kind of item covering the first wrong column of each differing line, traced from the DISPLAY or WRITE layout.

|  | `granite4:micro` | `granite4:tiny-h` |
|---|---|---|
| line extra | 1234808 | 73 |
| edited (Z , .) | 11771 | 8006 |
| line missing | 338 | 1389 |
| literal (wrong message or branch) | 666 | 533 |
| alphanumeric | 126 | 942 |
| unedited numeric | 11 | 867 |
| edited, with sign | 108 |  |

## What each repair did to the error it was shown

|  | `granite4:micro` | `granite4:tiny-h` |
|---|---|---|
| target gone | 17 | 7 |
| target reduced |  | 5 |
| target stayed | 22 | 17 |
| identical code returned | 21 | 31 |
| failed at an earlier stage |  |  |
| **repairs** | 60 | 60 |
