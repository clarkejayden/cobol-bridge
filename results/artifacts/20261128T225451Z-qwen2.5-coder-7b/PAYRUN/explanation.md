### Explanation of the COBOL Program

#### Data Layout

**Input Record (EMP-FILE):**
- **EMP-REC:**
  - **EMP-ID:** Employee ID (5 characters)
  - **EMP-NAME:** Employee Name (15 characters)
  - **EMP-DEPT:** Department (3 characters)
    - **KNOWN-DEPT:** Valid departments are "ENG", "OPS", "FIN", "HR "
  - **EMP-RATE:** Hourly Rate (3 digits, 2 decimal places)
  - **EMP-HOURS:** Hours Worked (3 digits, 1 decimal place)
  - **EMP-STATUS:** Employee Status (1 character)
    - **EMP-ACTIVE:** Active employees are marked with "A"
    - **EMP-LEAVE:** Employees on leave are marked with "L"

**Working Fields:**
- **WS-EOF:** Flag to indicate end of file (N initially, Y when end of file is reached)
- **WS-READ:** Counter for total records read
- **WS-PAID:** Counter for total records paid
- **WS-SKIPPED:** Counter for total records skipped
- **WS-OT-HOURS:** Overtime hours
- **WS-GROSS:** Gross pay
- **WS-TOTAL:** Total gross pay

**Output Record (PAY-FILE):**
- **PAY-LINE:**
  - **PL-ID:** Employee ID (5 characters)
  - **PL-NAME:** Employee Name (15 characters)
  - **PL-DEPT:** Department (3 characters)
  - **PL-GROSS:** Gross pay (formatted with commas and two decimal places)
  - **PL-FLAG:** Flag indicating overtime (9 characters)

**Output Counters:**
- **OUT-COUNT:** Total records processed
- **OUT-TOTAL:** Total gross pay

#### Business Logic

1. **Open Files:**
   - Open `EMP-FILE` for input and `PAY-FILE` for output.

2. **Read and Process Records:**
   - Loop through each record in `EMP-FILE` until the end of file is reached.
   - For each record:
     - Increment the `WS-READ` counter.
     - Call the `PAY-EMPLOYEE` subroutine to process the record.

3. **Process Employee Record:**
   - If the employee is not active or not in a known department, increment the `WS-SKIPPED` counter.
   - If the employee is active and in a known department:
     - If the employee worked more than 40 hours, calculate overtime hours and gross pay with time and a half.
     - If the employee worked 40 hours or less, calculate gross pay at the regular rate.
     - Increment the `WS-PAID` counter.
     - Add the gross pay to the `WS-TOTAL`.
     - Write the processed record to `PAY-FILE`.

4. **Close Files:**
   - Close both `EMP-FILE` and `PAY-FILE`.

5. **Display Totals:**
   - Display the total number of records read.
   - Display the total number of records paid.
   - Display the total number of records skipped.
   - Display the total gross pay.

#### Output

The program will print the following:
```
RECORDS READ  <total_records_read>
PAID         <total_records_paid>
SKIPPED      <total_records_skipped>
TOTAL GROSS  <total_gross_pay>
```

Where `<total_records_read>`, `<total_records_paid>`, `<total_records_skipped>`, and `<total_gross_pay>` are the respective counters and totals calculated during the execution of the program.