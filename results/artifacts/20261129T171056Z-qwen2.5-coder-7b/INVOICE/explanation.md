### Explanation of the COBOL Program

#### Data Layout

- **Input Record (`IN-REC`)**:
  - `IN-CUSTOMER`: 8-character customer identifier.
  - `IN-CLASS`: Character indicating customer class (`T` for Trade, `S` for Staff, `R` for Retail).
  - `IN-LINE`: Array of 3 invoice lines, each with:
    - `IN-QTY`: Quantity of items (3 digits).
    - `IN-PRICE`: Price per item (4 digits, 2 decimal places).
  - `IN-CREDIT`: Credit amount (5 digits, 2 decimal places).

- **Working Fields**:
  - `WS-I`: Loop counter.
  - `WS-LINE-AMT`: Line amount (7 digits, 2 decimal places).
  - `WS-GROSS`: Gross total (8 digits, 2 decimal places).
  - `WS-DISC-PCT`: Discount percentage (2 decimal places).
  - `WS-DISCOUNT`: Discount amount (7 digits, 2 decimal places).
  - `WS-TAX`: Tax amount (7 digits, 2 decimal places).
  - `WS-DUE`: Amount due (8 digits, 2 decimal places).

- **Output Fields**:
  - `OUT-LINE`: Array of 3 lines to display each invoice line.
  - `OUT-MONEY`: Field to display monetary values.
  - `OUT-DUE`: Field to display the final amount due.

#### Business Logic

1. **Accept Input**:
   - The program reads the input record (`IN-REC`).

2. **Display Invoice Header**:
   - It displays the invoice header with the customer identifier.

3. **Process Each Line**:
   - The program loops through each of the 3 invoice lines.
   - For each line, if the quantity (`IN-QTY`) is greater than 0:
     - It calculates the line amount (`WS-LINE-AMT`) by multiplying the quantity by the price.
     - It adds the line amount to the gross total (`WS-GROSS`).
     - It displays the line details in a formatted manner.

4. **Calculate Discount**:
   - Based on the customer class (`IN-CLASS`):
     - It sets the discount percentage (`WS-DISC-PCT`):
       - 15% for Trade customers.
       - 25% for Staff customers.
       - 0% for Retail customers.
   - It calculates the discount amount (`WS-DISCOUNT`) by applying the discount percentage to the gross total.

5. **Calculate Tax**:
   - It calculates the tax amount (`WS-TAX`) by applying an 8.25% tax rate to the gross total after discount.

6. **Calculate Amount Due**:
   - It calculates the final amount due (`WS-DUE`) by subtracting the discount and adding the tax, then subtracting the credit amount.

7. **Display Totals**:
   - It displays the gross total, discount, tax, credit, and the final amount due.

8. **Stop Execution**:
   - The program stops execution.

#### Output

The program prints the following:

1. **Invoice Header**:
   ```
   INVOICE FOR <CUSTOMER_ID>
   ```

2. **Invoice Lines**:
   ```
   LINE 1 X <QUANTITY> = <PRICE> = <AMOUNT>
   LINE 2 X <QUANTITY> = <PRICE> = <AMOUNT>
   LINE 3 X <QUANTITY> = <PRICE> = <AMOUNT>
   ```

3. **Totals**:
   ```
   GROSS     <GROSS_TOTAL>
   DISCOUNT  <DISCOUNT_AMOUNT>
   TAX       <TAX_AMOUNT>
   CREDIT    <CREDIT_AMOUNT>
   DUE       <AMOUNT_DUE>
   ```

Each value is formatted to match the specified picture clauses.