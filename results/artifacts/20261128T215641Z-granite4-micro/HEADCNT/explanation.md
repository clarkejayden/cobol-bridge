**Data Layout**

- **Input Record**: The program reads from `EMP-FILE`, which contains employee master records (`EMP-REC`). Each record includes employee ID, name, department, hourly rate, and employment status.
- **Working Fields**:
  - `DEPT-NAMES`: Contains department codes (`ENG`, `OPS`, `FIN`, `HR`).
  - `DEPT-CODE`: Indexed version of `DEPT-NAMES`.
  - `DEPT-COUNTS`: For each department, counts of active (`DC-ACTIVE`), on-leave (`DC-LEAVE`), and total rate sum (`DC-RATE-SUM`).
  - `WS-UNKNOWN`, `WS-OTHER`: Count of records with unknown or other department/status.
  - `WS-AVG`: Stores the average hourly rate for active staff.
  - `WS-I`: Loop counter for writing department summaries.
  - `OUT-N`: Stores the department code for output.
  - `SUM-LINE`: Holds formatted output for each department.
  - `SUM-REC`: Output record format for `DEPTSUM`.

**Business Logic**

1. **Initialization**: Opens `EMP-FILE` for input, initializes counters and variables, and opens `DEPTSUM` for output.

2. **Read Employee Records**: Iterates through `EMP-FILE`, updating department counts and rate sums based on employee status:
   - If `EMP-STATUS` is `A` (active), increments `DC-ACTIVE` and adds `EMP-RATE` to `DC-RATE-SUM`.
   - If `EMP-STATUS` is `L` (leave), increments `DC-LEAVE`.
   - If `EMP-DEPT` is unknown, increments `WS-UNKNOWN`.
   - If `EMP-STATUS` is other, increments `WS-OTHER`.

3. **Close Input File**: After processing all records, closes `EMP-FILE`.

4. **Write Department Summaries**: Opens `DEPTSUM` for output and iterates through `DEPT-CODE`:
   - For each department, writes the department code, active count, leave count, average rate (if active staff exist), and a note.
   - Writes "UNKNOWN DEPT" for departments with unknown department codes.
   - Writes "OTHER STATUS" for records with other statuses.

5. **Close Output File**: Closes `DEPTSUM`.

6. **Handle Unknown Departments**: After processing all records, displays "UNKNOWN DEPT" for departments with unknown department codes.

7. **Handle Other Statuses**: Displays "OTHER STATUS" for records with statuses other than `A` or `L`.

**Output**

- The program writes a summary line for each department (`ENG`, `OPS`, `FIN`, `HR`) to `DEPTSUM`, containing:
  - Department code
  - Number of active staff
  - Number of staff on leave
  - Average hourly rate of active staff (formatted to two decimal places)
  - A note indicating if there are no active staff ("NO STAFF")
- If there are records with unknown department codes, it outputs "UNKNOWN DEPT" for those.
- If there are records with other statuses, it outputs "OTHER STATUS".