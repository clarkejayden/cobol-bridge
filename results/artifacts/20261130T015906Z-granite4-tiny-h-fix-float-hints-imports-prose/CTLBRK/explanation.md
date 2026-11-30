This COBOL program processes a sequential file named "INFILE" containing records with a department code (IN-DEPT) and an amount (IN-AMT). It performs a control break subtotal whenever the department code changes and a grand total at the end.

The program initializes variables: WS-EOF indicates end of file, WS-FIRST tracks if it's the first record, WS-PREV stores the previous department code, WS-SUB accumulates the subtotal for the current department, and WS-GRAND holds the grand total.

When a record is read, if the department code differs from the previous one and it's not the first record, the PRINT-SUB procedure is called to display the subtotal for the previous department. Then, WS-FIRST is set to "N", WS-PREV is updated with the current department code, and the current amount is added to both WS-SUB and WS-GRAND.

After processing all records, if WS-FIRST is still "N" (meaning there were records), PRINT-SUB is called again to display the subtotal for the last department. The grand total is then moved to OUT-GRAND and displayed.

The program prints the department code followed by the subtotal for each department and finally displays the grand total. The output format is "DEPT <department_code> <subtotal>" and "GRAND <grand_total>".