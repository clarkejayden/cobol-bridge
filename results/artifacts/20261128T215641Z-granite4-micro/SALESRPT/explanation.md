**Data Layout**

- **Input Record**: The program reads from a file named `SALES-FILE`. Each record contains:
  - `SALE-REGION` (4 characters): Region code.
  - `SALE-REP` (6 characters): Sales representative (unused).
  - `SALE-AMOUNT` (5 digits + 2 decimal places): Sales amount.

- **Working Fields**:
  - `WS-EOF`: Flag for end-of-file (`'Y'` if reached).
  - `WS-PREV-REGION`: Stores the previous region for comparison.
  - `WS-REGION-TOTAL`: Total sales per region.
  - `WS-REGION-COUNT`: Number of sales records per region.
  - `WS-GRAND-TOTAL`: Grand total of all sales.
  - `WS-BREAKS`: Number of region breaks processed.
  - `WS-SKIPPED`: Sales records below the minimum amount.

**Business Logic**

1. **Initialization**:
   - Accepts a minimum sales amount (`PARM-REC`).
   - Opens `SALES-FILE` for input and `RPT-FILE` for output.
   - Initializes totals and counters to zero.

2. **Reading Sales Records**:
   - Reads each record from `SALES-FILE`.
   - If the end of the file is reached, sets `END-OF-FILE` to `TRUE`.
   - Calls `TAKE-SALE` for valid records.

3. **Handling End of File**:
   - After the loop, writes a grand total line to `RPT-FILE`.
   - Closes the input and output files.

4. **Processing Each Sale**:
   - **TAKE-SALE**:
     - Skips sales below `PARM-MIN`.
     - If the region changes, writes a region break line.
     - Updates totals and counters for the current region.
     - Adds the sale amount to the grand total.

5. **Writing Output**:
   - Writes region break lines with region, count, and total.
   - Writes the grand total line.
   - Writes the number of region breaks and skipped sales.

**Output**

- The program prints:
  - The number of region breaks.
  - The number of sales records skipped due to being below the minimum amount.