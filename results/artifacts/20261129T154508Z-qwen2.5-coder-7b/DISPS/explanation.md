This COBOL program, named `DISPS`, is designed to perform a simple arithmetic operation and display the results. Here's a breakdown of its components and functionality:

### Data Layout

- **Input Record (`IN-REC`)**:
  - `IN-A`: A signed numeric field with a precision of 5 digits and 2 decimal places. It is represented as `S9(5)V99` with a leading sign.
  - `IN-B`: Another signed numeric field with the same precision and format as `IN-A`.

- **Working Fields**:
  - `WS-DIFF`: A signed numeric field with a precision of 6 digits and 2 decimal places, used to store the result of the subtraction.
  - `WS-UNITS`: A signed numeric field with a precision of 3 digits, initialized to `-7`.

### Business Logic

1. **Accept Input**:
   - The program accepts input into the `IN-REC` record, which contains two numeric fields `IN-A` and `IN-B`.

2. **Subtraction**:
   - The program subtracts the value of `IN-B` from `IN-A` and stores the result in `WS-DIFF`.

3. **Display Results**:
   - The program displays the values of `IN-A`, `IN-B`, `WS-DIFF`, and `WS-UNITS` in a formatted manner.

### Output

The program prints the following lines to the console:

```
A     IN-A
B     IN-B
DIFF  WS-DIFF
UNITS -7
```

Where `IN-A`, `IN-B`, and `WS-DIFF` are the values of the respective fields after the subtraction operation.

### Example

If `IN-A` is `123.45` and `IN-B` is `67.89`, the output will be:

```
A     123.45
B     67.89
DIFF  55.56
UNITS -7
```

This output is formatted to match the precision and sign of the input and working fields.