### Explanation of the COBOL Program

#### Data Layout

**Input Record (`SALE-REC`):**
- `SALE-REGION`: A 4-character field representing the region (e.g., "NORT", "SOUT", "EAST", "WEST").
- `SALE-REP`: A 6-character field representing the salesperson.
- `SALE-AMOUNT`: A 9(5)V99 field representing the sale amount.

**Working Fields:**
- `PARM-MIN`: A 9(5)V99 field to store the minimum sale amount from the input parameter.
- `WS-EOF`: A flag to indicate the end of file.
- `WS-PREV-REGION`: A 4-character field to store the previous region.
- `WS-REGION-TOTAL`: A 9(7)V99 field to store the total sales for the current region.
- `WS-REGION-COUNT`: A 9(4) field to store the count of sales for the current region.
- `WS-GRAND-TOTAL`: A 9(9)V99 field to store the grand total sales.
- `WS-BREAKS`: A 9(4) field to store the number of region breaks.
- `WS-SKIPPED`: A 9(4) field to store the number of sales skipped due to being below the minimum amount.

**Output Record (`RPT-LINE`):**
- `RL-LABEL`: A 6-character field for the label (e.g., "REGION", "TOTAL").
- `RL-REGION`: A 4-character field for the region.
- `RL-COUNT`: A 3-digit field for the count of sales.
- `RL-AMOUNT`: A 12-character field for the total sales amount.

**Output Fields:**
- `OUT-N`: A 3-digit field for displaying the number of regions and skipped sales.

#### Business Logic

1. **Initialization:**
   - The program reads the minimum sale amount from the input parameter (`PARM-MIN`).
   - It opens the input file (`SALES-FILE`) and the output file (`RPT-FILE`).

2. **Processing Sales Records:**
   - The program reads each sale record from the input file.
   - If the record is valid (i.e., the region is one of "NORT", "SOUT", "EAST", "WEST") and the sale amount is greater than or equal to the minimum amount, it processes the sale.
   - If the region changes, it writes a subtotal line for the previous region and updates the previous region to the current one.
   - It increments the count of sales and the total sales for the current region and updates the grand total.

3. **Handling End of File:**
   - When the end of file is reached, if there is a previous region, it writes a subtotal line for that region.
   - It writes a grand total line and closes the files.

4. **Output:**
   - The program displays the number of regions and the number of sales skipped due to being below the minimum amount.

#### Output

The program prints the following:
- The number of regions processed.
- The number of sales skipped due to being below the minimum amount.

The output is formatted as follows:
```
REGIONS  <number_of_regions>
SKIPPED  <number_of_skipped_sales>
```

### Example Output

If the input file contains the following records:
```
NORT,REP1,100.00
NORT,REP2,200.00
SOUT,REP3,150.00
SOUT,REP4,250.00
EAST,REP5,300.00
EAST,REP6,350.00
WEST,REP7,400.00
WEST,REP8,450.00
```
And the minimum sale amount is 100.00, the output will be:
```
REGIONS  4
SKIPPED  0
```