This COBOL program searches a table to find the tax rate for a given state code. Here's a concise explanation of its data layout and business logic:

Data Layout:
- IN-REC: Holds the input state code (IN-CODE), a 2-character PIC X field. It has an 88-level indicator KNOWN-CODE that accepts specific state codes ("NY", "NJ", "CA", "TX").
- WS-TABLE-DATA: Contains 4 fixed tax rate entries, each 6 characters long (PIC X(6)), with values like "NY0400", "NJ0663", etc.
- WS-TABLE: Redefines WS-TABLE-DATA to create an indexed table (4 occurrences) with 2 PIC X(2) fields (WS-STATE) and a PIC 9V999 field (WS-RATE) for each entry.
- OUT-RATE: A 9.999 PIC 9V999 field to store the retrieved tax rate.

Business Logic:
1. Accepts the input state code (IN-CODE) from IN-REC.
2. Sets the index (WS-IX) to 1.
3. Searches the WS-ENTRY table for a match between IN-CODE and WS-STATE.
   - If not found, displays "NOT FOUND [IN-CODE]".
   - If found, moves the corresponding WS-RATE to OUT-RATE.
   - Displays "STATE [WS-STATE] RATE [OUT-RATE]".
4. Ends the search and stops the program.

In plain English, the program looks up the tax rate for a given state code in a predefined table. If the state code is found, it displays the state and its corresponding tax rate. If not found, it displays "NOT FOUND" along with the input state code.