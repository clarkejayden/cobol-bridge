# Every error: corpus, base prompt, fixes: float-hints, imports, prose, focused feedback, 6 runs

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
| runtime exception | 13 (288) | 18 (315) |
| output: lines missing or extra | 20 (1235314) | 24 (1535) |
| output: spacing / field width | 14 (347) | 22 (371) |
| output: leading zeros or sign wrong | 11 (87) | 27 (330) |
| output: same digits, decimal point or grouping wrong | 9 (160) | 6 (92) |
| output: wrong numeric value | 25 (11261) | 24 (7823) |
| output: wrong text | 20 (663) | 29 (1271) |
| **failed attempts** | 90 | 90 |

## Wrong output lines, by the COBOL item that printed them

The kind of item covering the first wrong column of each differing line, traced from the DISPLAY or WRITE layout.

|  | `granite4:micro` | `granite4:tiny-h` |
|---|---|---|
| line extra | 1234810 | 75 |
| edited (Z , .) | 11596 | 7935 |
| line missing | 504 | 1460 |
| literal (wrong message or branch) | 728 | 533 |
| alphanumeric | 110 | 714 |
| unedited numeric | 11 | 705 |
| edited, with sign | 73 |  |

## What each repair did to the error it was shown

|  | `granite4:micro` | `granite4:tiny-h` |
|---|---|---|
| target gone | 18 | 4 |
| target reduced | 1 | 8 |
| target stayed | 20 | 21 |
| identical code returned | 21 | 27 |
| failed at an earlier stage |  |  |
| **repairs** | 60 | 60 |
