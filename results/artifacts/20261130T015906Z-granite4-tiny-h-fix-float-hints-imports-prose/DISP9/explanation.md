This COBOL program, named DISP9, processes a single input record containing a quantity (IN-QTY) and a price (IN-PRICE). The quantity is a 4-digit unsigned integer, while the price is a 3-digit decimal number with two decimal places.

The program initializes a working total (WS-TOTAL) to store the calculated total amount and a working count (WS-COUNT) to keep track of the number of records processed. The count starts at 0.

Upon accepting an input record, the program computes the total by multiplying the quantity and price and storing the result in WS-TOTAL. It then increments the count by 1.

The program proceeds to display the following information for each input record:
1. The quantity (IN-QTY)
2. The price (IN-PRICE)
3. The calculated total (WS-TOTAL)
4. The current count (WS-COUNT)

The output is formatted with labels ("QTY", "PRICE", "TOTAL", "COUNT") followed by the respective values. The values are displayed as-is, without any additional formatting or separators.

In summary, DISP9 accepts an input record with a quantity and price, calculates the total by multiplying them, and displays the quantity, price, total, and count for each record processed. The program does not perform any looping or conditional logic beyond processing a single record.