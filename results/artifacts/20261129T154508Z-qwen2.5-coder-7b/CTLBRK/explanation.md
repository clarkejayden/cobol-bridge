### Explanation of the COBOL Program

#### Data Layout

- **Input Record (`IN-REC`)**:
  - `IN-DEPT`: A two-character field representing a department code (`AA`, `BB`, `CC`).
  - `IN-AMT`: A four-digit number followed by two decimal places representing an amount.

- **Working Fields**:
  - `WS-EOF`: A flag indicating the end of file (`"Y"` if EOF, `"N"` otherwise).
  - `WS-FIRST`: A flag indicating if it's the first record (`"Y"` if first, `"N"` otherwise).
  - `WS-PREV`: A field to store the previous department code.
  - `WS-SUB`: A field to accumulate the subtotal for the current department.
  - `WS-GRAND`: A field to accumulate the grand total.
  - `OUT-SUB`: A formatted field to display the subtotal.
  - `OUT-GRAND`: A formatted field to display the grand total.

#### Business Logic

1. **Initialization**:
   - The program opens the input file (`IN-FILE`).
   - It initializes flags and accumulators.

2. **Processing Records**:
   - The program reads each record from the input file until the end of file is reached.
   - For each record, it checks if the department code (`IN-DEPT`) has changed since the last record.
   - If the department code has changed and it's not the first record, it prints the subtotal for the previous department.
   - It updates the previous department code and accumulates the amount in the subtotal and grand total.

3. **Printing Results**:
   - After processing all records, if there are any accumulated subtotals, it prints the grand total.

#### Output

- The program prints the subtotal for each department change and the grand total at the end.
- The output format is:
  - `DEPT <department_code> <subtotal>`
  - `GRAND <grand_total>`

### Example Output

Given the input data:
```
AA 100.00
AA 200.00
BB 150.00
CC 300.00
CC 400.00
```

The output will be:
```
DEPT AA 300.00
DEPT BB 150.00
DEPT CC 700.00
GRAND 1150.00
```