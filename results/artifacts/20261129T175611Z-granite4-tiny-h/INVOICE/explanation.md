This COBOL program generates an invoice for a customer. It takes input data from the IN-REC record, which includes the customer name (8 characters), invoice class (T for trade, S for staff, or R for retail), three line items (quantity and price for each), and an optional credit amount.

The program iterates through the three line items, checking if the quantity is greater than zero. If so, it calculates the line item amount by multiplying the quantity and price. It adds this amount to the gross total and displays the line item details (line number, quantity, price, and amount) on the output.

Based on the invoice class, the program applies a discount percentage (15% for trade, 25% for staff, and 0% for retail) to the gross total. It then calculates the discount amount, tax (8.25%), and the final due amount by subtracting the discount and adding the tax and credit.

The program displays the gross amount, discount, tax, credit, and due amount on the output invoice. Finally, it stops running.