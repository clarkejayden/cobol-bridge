This COBOL program reads records from a line sequential file named "INFILE". Each record contains an ID (4 characters) and an amount (5 digits, 2 decimal places). The program counts records, sums amounts, and stores the last ID processed.

1. Data layout:
   - Input record: IN-REC with IN-ID (PIC X(4)) and IN-AMT (PIC 9(5)V99)
   - Working fields: WS-EOF (PIC X), WS-COUNT (PIC 9(5)), WS-TOTAL (PIC 9(7)V99), WS-LAST (PIC X(4))

2. Business logic:
   - Open the input file
   - Read records until end of file
     - If end of file reached, set WS-EOF to true
     - Otherwise, increment WS-COUNT, add IN-AMT to WS-TOTAL, and store IN-ID in WS-LAST
   - Close the file
   - Display the count of records, total amount, and the last ID

3. Output:
   - Displays "RECORDS" followed by the count of records
   - Displays "TOTAL" followed by the total amount
   - Displays "LAST" enclosed in square brackets followed by the last ID

The program is concise and performs a simple read operation on the input file, aggregating the count and total of the amounts while keeping track of the last ID processed.