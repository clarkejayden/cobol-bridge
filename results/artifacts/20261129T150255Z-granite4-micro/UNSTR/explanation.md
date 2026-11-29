The COBOL program named UNSTR accepts a single input record containing up to four comma-separated fields. The input record is defined as IN-REC with a PIC X(30) and a sample value of "AB,CD,EF,X,Y,Z,W" or "NO COMMAS HERE".

The program declares three working fields (WS-A, WS-B, WS-C) with a PIC X(8) to store the individual fields from the input record. It also declares a working field WS-N with a PIC 9 to count the number of fields.

In the procedure division, the program performs the following steps:
1. Accepts the input record into IN-REC.
2. Moves spaces to WS-A, WS-B, and WS-C to initialize them.
3. Unstrings the IN-REC using the comma (",") as the delimiter, storing the fields into WS-A, WS-B, and WS-C, and tallying the number of fields into WS-N.

Finally, the program displays the values of WS-A, WS-B, and WS-C, followed by the number of fields (WS-N).

In summary, the program takes a comma-separated input record, splits it into three fields, and displays the values of these fields along with the count of fields.