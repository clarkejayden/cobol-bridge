The COBOL program named DISPS accepts two signed numeric values (IN-A and IN-B) from the user via the IN-REC record. Both fields are defined as S9(5)V99, which means they can hold a 5-digit integer part and a 2-digit fractional part, with the sign stored separately.

The program then calculates the difference between IN-A and IN-B and stores the result in WS-DIFF. It displays the values of IN-A, IN-B, and WS-DIFF, followed by the constant WS-UNITS, which is initialized to -7.

In summary, the program accepts two signed numeric values, calculates their difference, and displays the original values and the difference, along with a constant value of -7.