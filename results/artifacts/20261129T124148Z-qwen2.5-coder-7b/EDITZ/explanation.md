This COBOL program, named `EDITZ`, processes an input record containing an amount and a count, and then formats and displays these values in various ways. Here's a breakdown of the data layout, business logic, and output:

### Data Layout
- **Input Record (`IN-REC`)**:
  - `IN-AMT`: A numeric field with a picture clause `9(6)V99`, meaning it can hold up to 6 digits before the decimal point and 2 digits after.
  - `IN-N`: A numeric field with a picture clause `9(3)`, meaning it can hold up to 3 digits.

- **Working Fields**:
  - `OUT-AMT`: A picture clause `ZZZ,ZZ9.99` for formatted output of the amount, with commas and two decimal places.
  - `OUT-N`: A picture clause `ZZ9` for formatted output of the count, with leading zeros if necessary.
  - `OUT-BLANK`: A picture clause `ZZZ` for formatted output of the count, with leading spaces if necessary.
  - `OUT-STARS`: A picture clause `***,**9.99` for formatted output of the amount, with leading asterisks and two decimal places.

### Business Logic
1. **Accept Input**: The program reads the input record (`IN-REC`), which contains the amount and count.
2. **Copy Values**:
   - The amount (`IN-AMT`) is copied to `OUT-AMT`, `OUT-STARS`, and `OUT-BLANK`.
   - The count (`IN-N`) is copied to `OUT-N` and `OUT-BLANK`.
3. **Display Output**:
   - The program displays the formatted amount (`OUT-AMT`).
   - The program displays the formatted count (`OUT-N`).
   - The program displays the formatted count with leading spaces (`OUT-BLANK`).
   - The program displays the formatted amount with leading asterisks (`OUT-STARS`).

### Output
The program prints the following lines:
- `AMOUNT [formatted amount]`
- `COUNT  [formatted count]`
- `BLANK  [formatted count with leading spaces]`
- `STARS  [formatted amount with leading asterisks]`

Where `formatted amount` and `formatted count` are the values of `OUT-AMT` and `OUT-N` respectively, formatted according to their picture clauses.

### Example
If the input record contains:
- `IN-AMT = 1234.56`
- `IN-N = 789`

The output will be:
```
AMOUNT [ 1,234.56]
COUNT  [ 789]
BLANK  [ 789]
STARS  [*1,234.56]
```

This output shows the amount and count formatted with commas, leading spaces, and leading asterisks as specified in the picture clauses.