This COBOL program processes a comma-separated input record and extracts its components into separate fields. Here's a concise explanation of its functionality:

Data Layout:
- IN-REC: A 30-character input record (PIC X(30)) with sample values like "AB,CD,EF" "ONE,,THREE" "X,Y,Z,W" "NO COMMAS HERE".
- WS-A, WS-B, WS-C: Three 8-character working fields (PIC X(8)) to store the extracted components.
- WS-N: A numeric working field (PIC 9) initialized to 0, used for tallying the number of fields extracted.

Business Logic:
1. The program accepts the input record (IN-REC) and initializes the working fields (WS-A, WS-B, WS-C) with spaces.
2. It uses the UNSTRING statement to split the IN-LINE field based on commas (",") as the delimiter.
   - The extracted components are assigned to WS-A, WS-B, and WS-C in order.
   - The TALLYING phrase counts the number of fields successfully extracted and stores the count in WS-N.
3. After the UNSTRING operation, the program displays the values of WS-A, WS-B, and WS-C, along with the number of fields extracted (WS-N).

Output:
The program prints the following:
- "A [value of WS-A]"
- "B [value of WS-B]"
- "C [value of WS-C]"
- "FIELDS [value of WS-N]"

The output shows the extracted components from the input record, separated by square brackets, and the total number of fields found.

In summary, this program takes a comma-separated input record, extracts its components into separate fields, and displays the values along with the count of fields found. It demonstrates the use of the UNSTRING statement with the TALLYING clause to process and count the extracted fields.