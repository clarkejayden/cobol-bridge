### Explanation of the COBOL Program

#### Data Layout

- **Input Record (`IN-REC`)**:
  - `IN-AGE`: A three-digit numeric field representing the age of the individual.
    - `CHILD`: Ranges from 0 to 12.
    - `TEEN`: Ranges from 13 to 19.
    - `SENIOR`: Ranges from 65 to 120.
  - `IN-MEMBER`: A single character field indicating membership status.
    - `MEMBER`: Value is "Y".

- **Working Fields**:
  - `WS-FEE`: A three-digit numeric field used to store the calculated fee.
  - `OUT-FEE`: A two-digit numeric field used to store the formatted fee for display.

#### Business Logic

1. **Accept Input Record**: The program reads the input record (`IN-REC`), which includes the age and membership status.

2. **Fee Calculation**:
   - The program uses an `EVALUATE TRUE ALSO TRUE` structure to determine the fee based on the age and membership status.
   - The logic is as follows:
     - If the age is `CHILD` (0-12) and the individual is a `MEMBER`, the fee is set to 0.
     - If the age is `TEEN` (13-19) and the individual is a `MEMBER`, the fee is set to 5.
     - If the age is `TEEN` (13-19) and the individual is not a `MEMBER`, the fee is set to 8.
     - If the age is `SENIOR` (65-120), the fee is set to 6.
     - If the individual is a `MEMBER` and the age is not `CHILD`, `TEEN`, or `SENIOR`, the fee is set to 10.
     - For all other cases, the fee is set to 15.

3. **Fee Output**:
   - The calculated fee (`WS-FEE`) is moved to `OUT-FEE` and displayed in a two-digit format.
   - The program also evaluates the age to determine the group category (`GROUP CHILD`, `GROUP TEEN`, `GROUP SENIOR`, or `GROUP ADULT`) and displays it.

4. **Stop Run**: The program terminates after displaying the fee and group category.

#### Output

The program prints the calculated fee and the corresponding group category based on the input age and membership status. The output format is as follows:

- **Fee**: Displayed as a two-digit number.
- **Group Category**: Displayed as a string.

For example, if the input is:
- `IN-AGE`: 15
- `IN-MEMBER`: "Y"

The output will be:
```
FEE  5
GROUP TEEN
```