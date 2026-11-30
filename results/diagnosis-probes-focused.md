# Every error: corpus/probes, base prompt, fixes: float-hints, imports, prose, focused feedback, 6 runs

288 attempts re-run; 0 reached a different stage than when recorded (timeouts are the only expected source).

## Every error, by category

Failed attempts showing each category, with total occurrences in brackets (javac errors, floating-point lines, failing cases or differing output lines).

|  | `granite4:micro` | `granite4:tiny-h` |
|---|---|---|
| compile: missing import | 3 (3) |  |
| compile: undeclared or out-of-scope variable |  | 4 (9) |
| compile: method that does not exist (invented or wrong type) | 5 (8) | 2 (2) |
| compile: type error | 53 (127) | 25 (79) |
| compile: malformed Java | 2 (6) |  |
| runtime exception | 17 (402) | 45 (771) |
| output: lines missing or extra | 9 (162) | 30 (656) |
| output: spacing / field width | 30 (266) | 15 (605) |
| output: leading zeros or sign wrong | 14 (442) | 40 (852) |
| output: same digits, decimal point or grouping wrong | 30 (909) | 44 (1398) |
| output: wrong numeric value | 38 (716) | 32 (757) |
| output: wrong text | 49 (2008) | 70 (845) |
| **failed attempts** | 144 | 144 |

## Wrong output lines, by the COBOL item that printed them

The kind of item covering the first wrong column of each differing line, traced from the DISPLAY or WRITE layout.

|  | `granite4:micro` | `granite4:tiny-h` |
|---|---|---|
| literal (wrong message or branch) | 1880 | 606 |
| edited (Z , .) | 936 | 738 |
| unedited numeric | 462 | 813 |
| alphanumeric | 234 | 1022 |
| unedited numeric, decimal | 367 | 414 |
| line missing |  | 656 |
| unedited numeric, signed, decimal |  | 648 |
| edited, with sign | 396 |  |
| unedited numeric, signed |  | 216 |
| line extra | 162 |  |
| edited, currency | 66 |  |

## What each repair did to the error it was shown

|  | `granite4:micro` | `granite4:tiny-h` |
|---|---|---|
| target gone | 20 | 12 |
| target reduced | 13 | 7 |
| target stayed | 27 | 27 |
| identical code returned | 30 | 46 |
| failed at an earlier stage | 6 | 4 |
| **repairs** | 96 | 96 |
