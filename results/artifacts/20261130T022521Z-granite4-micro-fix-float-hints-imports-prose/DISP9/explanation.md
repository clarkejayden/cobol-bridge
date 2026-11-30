The COBOL program named DISP9 accepts a single input record containing an integer quantity (IN-QTY) and a price with cents (IN-PRICE) separated by a decimal point. The quantity is stored in a 4-digit unsigned numeric field (PIC 9(4)), while the price is stored in a 3-digit integer followed by two decimal places (PIC 9(3)V99).

The program calculates the total cost by multiplying the quantity by the price (WS-TOTAL = IN-QTY * IN-PRICE) and increments a counter (WS-COUNT) by 1.

Finally, the program displays the input quantity, price, calculated total, and the count value, each on a separate line. The output format is unedited and unsigned, with the total formatted to display up to 7 digits followed by a decimal point and two additional digits (PIC 9(7)V99).