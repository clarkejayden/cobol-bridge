# Every error: corpus/probes, base prompt, fixes: float-hints, imports, prose, 6 runs

288 attempts re-run; 0 reached a different stage than when recorded (timeouts are the only expected source).

## Every error, by category

Failed attempts showing each category, with total occurrences in brackets (javac errors, floating-point lines, failing cases or differing output lines).

|  | `granite4:micro` | `granite4:tiny-h` |
|---|---|---|
| compile: missing import | 3 (3) |  |
| compile: undeclared or out-of-scope variable | 3 (4) |  |
| compile: method that does not exist (invented or wrong type) | 5 (14) | 2 (2) |
| compile: type error | 47 (85) | 23 (83) |
| compile: malformed Java | 2 (6) |  |
| compile: other |  | 3 (14) |
| runtime exception | 21 (474) | 48 (820) |
| output: lines missing or extra | 7 (126) | 28 (457) |
| output: spacing / field width | 32 (282) | 18 (738) |
| output: leading zeros or sign wrong | 13 (434) | 36 (622) |
| output: same digits, decimal point or grouping wrong | 35 (1224) | 43 (1682) |
| output: wrong numeric value | 38 (1250) | 41 (1171) |
| output: wrong text | 48 (2010) | 63 (859) |
| **failed attempts** | 144 | 144 |

## Wrong output lines, by the COBOL item that printed them

The kind of item covering the first wrong column of each differing line, traced from the DISPLAY or WRITE layout.

|  | `granite4:micro` | `granite4:tiny-h` |
|---|---|---|
| literal (wrong message or branch) | 1772 | 650 |
| edited (Z , .) | 1134 | 800 |
| alphanumeric | 52 | 1558 |
| unedited numeric | 442 | 978 |
| edited, with sign | 1188 |  |
| unedited numeric, decimal | 414 | 414 |
| unedited numeric, signed, decimal |  | 504 |
| line missing |  | 457 |
| edited, currency | 198 |  |
| unedited numeric, signed |  | 168 |
| line extra | 126 |  |

## What each repair did to the error it was shown

|  | `granite4:micro` | `granite4:tiny-h` |
|---|---|---|
| target gone | 22 | 13 |
| target reduced | 8 | 3 |
| target stayed | 32 | 34 |
| identical code returned | 31 | 42 |
| failed at an earlier stage | 3 | 4 |
| **repairs** | 96 | 96 |
