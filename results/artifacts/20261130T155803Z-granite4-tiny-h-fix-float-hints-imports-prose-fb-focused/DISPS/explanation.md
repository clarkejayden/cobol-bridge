This COBOL program processes a single input record containing two signed numeric fields, IN-A and IN-B, each with a value up to 5 digits before the decimal point and 2 digits after. It also uses a few working fields for calculations and display purposes.

The program accepts the input record into the IN-REC structure. It then subtracts the value of IN-B from IN-A and stores the result in the WS-DIFF field. Next, it displays the values of IN-A, IN-B, the difference (WS-DIFF), and a constant value of -7 in the WS-UNITS field.

The output is formatted as follows:
- "A     " followed by the value of IN-A
- "B     " followed by the value of IN-B
- "DIFF  " followed by the value of WS-DIFF
- "UNITS " followed by the value of WS-UNITS

The program then stops execution. The business logic involves accepting an input record, performing a subtraction operation, and displaying the original values along with the calculated difference and a constant value.