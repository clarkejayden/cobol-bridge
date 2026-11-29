### Explanation of the COBOL Program

#### Data Layout

- **Input Record (`IN-REC`)**:
  - `IN-A`: A numeric field with a picture clause `9(4)V999`, meaning it can hold up to 4 digits before the decimal point and 3 digits after.
  - `IN-B`: A numeric field with a picture clause `9(2)V9`, meaning it can hold up to 2 digits before the decimal point and 1 digit after. It also has a condition name `B-ZERO` that evaluates to true if `IN-B` is zero.

- **Working Fields**:
  - `WS-TRUNC`: A numeric field with a picture clause `9(6)V99` used to store the result of `IN-A * 1.075` without rounding.
  - `WS-ROUND`: A numeric field with a picture clause `9(6)V99` used to store the result of `IN-A * 1.075` with rounding.
  - `WS-DIV-T`: A numeric field with a picture clause `9(6)V99` used to store the result of `IN-A / IN-B` without rounding.
  - `WS-DIV-R`: A numeric field with a picture clause `9(6)V99` used to store the result of `IN-A / IN-B` with rounding.
  - `OUT-AMT`: A numeric field with a picture clause `ZZZ,ZZ9.99` used to format the output amount.

#### Business Logic

1. **Accept Input**:
   - The program accepts an input record `IN-REC` which contains two numeric fields `IN-A` and `IN-B`.

2. **Compute Taxed Amounts**:
   - `WS-TRUNC` is computed as `IN-A * 1.075` without rounding.
   - `WS-ROUND` is computed as `IN-A * 1.075` with rounding.
   - The results are stored in `OUT-AMT` and displayed with the label "TAXED TRUNCATED" and "TAXED ROUNDED".

3. **Handle Division by Zero**:
   - If `IN-B` is zero (i.e., `B-ZERO` is true), the program displays "DIVIDE BY ZERO".
   - Otherwise, it performs two divisions:
     - `WS-DIV-T` is computed as `IN-A / IN-B` without rounding.
     - `WS-DIV-R` is computed as `IN-A / IN-B` with rounding.
     - The results are stored in `OUT-AMT` and displayed with the labels "RATIO TRUNCATED" and "RATIO ROUNDED".

#### Output

The program prints the following:
- "TAXED TRUNCATED" followed by the value of `OUT-AMT` after computing `IN-A * 1.075` without rounding.
- "TAXED ROUNDED" followed by the value of `OUT-AMT` after computing `IN-A * 1.075` with rounding.
- If `IN-B` is zero, it prints "DIVIDE BY ZERO".
- If `IN-B` is not zero, it prints "RATIO TRUNCATED" followed by the value of `OUT-AMT` after computing `IN-A / IN-B` without rounding.
- It also prints "RATIO ROUNDED" followed by the value of `OUT-AMT` after computing `IN-A / IN-B` with rounding.

### Example Output

If `IN-A = 1234.56` and `IN-B = 100`:
- "TAXED TRUNCATED 1325.67"
- "TAXED ROUNDED   1325.68"
- "RATIO TRUNCATED 12.35"
- "RATIO ROUNDED   12.35"

If `IN-A = 1234.56` and `IN-B = 0`:
- "DIVIDE BY ZERO"