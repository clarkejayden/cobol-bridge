This COBOL program generates an invoice for a customer based on three line items, applies a customer discount based on the customer class, calculates tax, and displays the invoice details.

Data layout:
- IN-REC: Holds customer ID (IN-CUSTOMER), class (IN-CLASS), quantity (IN-QTY), price (IN-PRICE), discount (IN-CREDIT).
- WS-I: Index for iterating through line items.
- WS-LINE-AMT: Line item total.
- WS-GROSS: Total invoice amount.
- WS-DISC-PCT: Discount percentage.
- WS-DISCOUNT: Discount amount.
- WS-TAX: Tax amount.
- WS-DUE: Amount due after discounts and tax.
- OUT-LINE: Format for each line item in the invoice.
- OUT-MONEY: Format for displaying monetary values.
- OUT-DUE: Format for displaying the total due.

Business logic:
1. Accept input record (IN-REC) containing customer ID, class, quantity, and price for three line items.
2. Display the customer name.
3. Iterate through each line item:
   - If quantity is greater than 0, calculate line item total (WS-LINE-AMT) and add it to the gross total (WS-GROSS).
   - Display the formatted line item details.
4. Determine the discount percentage based on the customer class:
   - CLASS-TRADE: 15%
   - CLASS-STAFF: 25%
   - Other: 0%
5. Calculate the discount amount (WS-DISCOUNT) by multiplying the gross total by the discount percentage.
6. Calculate the tax amount (WS-TAX) by multiplying the gross total minus discount by 8.25%.
7. Calculate the amount due (WS-DUE) by subtracting the discount and adding the tax to the gross total, then subtracting the credit.
8. Display the gross total, discount, tax, credit, and due amount in the specified formats.

The program prints the invoice details, including each line item, gross total, discount, tax, credit, and due amount, formatted as specified in the OUT-LINE, OUT-MONEY, and OUT-DUE variables.