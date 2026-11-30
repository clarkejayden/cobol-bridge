This COBOL program, named MOVEX, processes an input record containing a name (up to 10 characters) and a number (up to 6 digits). It then performs various moves between fields of different sizes and displays the results.

The program defines three working storage sections: IN-REC, WS-SHORT, WS-LONG, WS-RIGHT, and WS-SMALL. IN-REC holds the input data, while the other sections are used for intermediate storage and formatting.

The program accepts the input record and moves the name to WS-SHORT, WS-LONG, and WS-RIGHT. The name is truncated or padded with spaces to fit the respective fields. The number is moved to WS-SMALL, which truncates any excess digits.

Finally, the program displays the contents of the working fields:
- SHORT: The truncated or padded name, right-aligned within 4 characters.
- LONG: The name padded with spaces to a length of 14 characters.
- RIGHT: The name right-aligned within 12 characters.
- SMALL: The numeric value, truncated if necessary, displayed as a 3-digit number.

The program outputs the results in a specific format, with square brackets around the field names and the values displayed accordingly.