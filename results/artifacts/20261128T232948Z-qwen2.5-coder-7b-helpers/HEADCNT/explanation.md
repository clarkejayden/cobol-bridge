### Explanation of the COBOL Program

#### Data Layout

**Input Record (EMP-FILE):**
- **EMP-REC:**
  - **EMP-ID:** Employee ID (5 characters)
  - **EMP-NAME:** Employee Name (15 characters)
  - **EMP-DEPT:** Department (3 characters)
    - **KNOWN-DEPT:** Valid departments are "ENG", "OPS", "FIN", "HR "
  - **EMP-RATE:** Hourly Rate (9 characters, 3 digits, 2 decimal places)
  - **EMP-HOURS:** Hours Worked (9 characters, 3 digits, 1 decimal place)
  - **EMP-STATUS:** Status (1 character)
    - **EMP-ACTIVE:** Active employees (value "A")
    - **EMP-LEAVE:** On-leave employees (value "L")

**Working Fields:**
- **WS-EOF:** End of File flag (1 character)
- **DEPT-NAMES:** Array of valid department codes (4 entries)
- **DEPT-TABLE:** Indexed table of department codes (4 entries)
- **DEPT-COUNTS:** Table to store counts and sums for each department
  - **DC-ACTIVE:** Count of active employees
  - **DC-LEAVE:** Count of on-leave employees
  - **DC-RATE-SUM:** Sum of hourly rates for active employees
- **WS-UNKNOWN:** Count of employees in unknown departments
- **WS-OTHER:** Count of employees with other statuses
- **WS-AVG:** Average hourly rate for active employees
- **WS-I:** Loop index
- **SUM-LINE:** Output line for each department
  - **SL-DEPT:** Department code
  - **SL-ACTIVE:** Count of active employees
  - **SL-LEAVE:** Count of on-leave employees
  - **SL-AVG:** Average hourly rate
  - **SL-NOTE:** Note if no staff
- **OUT-N:** Output variable for display

**Output Record (SUM-FILE):**
- **SUM-REC:** Output line for each department (40 characters)

#### Business Logic

1. **Open Input File (EMP-FILE):**
   - Open the input file for reading.

2. **Read and Tally Employees:**
   - Loop through each record in the input file.
   - For each record, search the department code in the `DEPT-TABLE`.
   - If the department is known, update the corresponding counts and sums in `DEPT-COUNTS`.
   - If the department is unknown, increment `WS-UNKNOWN`.
   - If the employee status is other than active or leave, increment `WS-OTHER`.

3. **Close Input File:**
   - Close the input file after reading all records.

4. **Open Output File (SUM-FILE):**
   - Open the output file for writing.

5. **Write Department Summary:**
   - Loop through each department in `DEPT-TABLE`.
   - For each department, calculate the average hourly rate of active employees.
   - Write a summary line to the output file with the department code, active count, on-leave count, and average rate.
   - If there are no active employees, note "NO STAFF".

6. **Close Output File:**
   - Close the output file after writing all summary lines.

7. **Display Counts:**
   - Display the count of employees in unknown departments.
   - Display the count of employees with other statuses.

8. **Stop Run:**
   - End the program.

#### Output

The program will output one summary line per department to the file `DEPTSUM`, formatted as follows:

```
ENG   10    5     123.45
OPS   20    10    150.00
FIN   15    7     130.00
HR    5     2     140.00
```

Where:
- The first column is the department code.
- The second column is the count of active employees.
- The third column is the count of on-leave employees.
- The fourth column is the average hourly rate of active employees.

Additionally, the program will display the counts of employees in unknown departments and those with other statuses.