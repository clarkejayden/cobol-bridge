This COBOL program, named `MOVEX`, demonstrates how data is moved between fields of different sizes and formats. Here's a breakdown of its components and functionality:

### Data Layout

- **Input Record (`IN-REC`)**:
  - `IN-NAME`: An alphanumeric field of length 10.
  - `IN-NUM`: A numeric field of length 6.

- **Working Storage**:
  - `WS-SHORT`: An alphanumeric field of length 4.
  - `WS-LONG`: An alphanumeric field of length 14.
  - `WS-RIGHT`: An alphanumeric field of length 12, justified to the right.
  - `WS-SMALL`: A numeric field of length 3.

### Business Logic

1. **Accept Input Record**:
   - The program reads input into the `IN-REC` record.

2. **Move Data**:
   - `IN-NAME` is moved to `WS-SHORT`, `WS-LONG`, and `WS-RIGHT`.
   - `IN-NUM` is moved to `WS-SMALL`.

3. **Display Output**:
   - The program prints the values of `WS-SHORT`, `WS-LONG`, `WS-RIGHT`, and `WS-SMALL`.

### Detailed Steps

1. **Accept Input**:
   - The program waits for input, which is stored in `IN-REC`.

2. **Move Data**:
   - **`IN-NAME` to `WS-SHORT`**:
     - The first 4 characters of `IN-NAME` are copied to `WS-SHORT`.
   - **`IN-NAME` to `WS-LONG`**:
     - The first 14 characters of `IN-NAME` are copied to `WS-LONG`.
   - **`IN-NAME` to `WS-RIGHT`**:
     - The first 12 characters of `IN-NAME` are copied to `WS-RIGHT`, right-justified.
   - **`IN-NUM` to `WS-SMALL`**:
     - The first 3 digits of `IN-NUM` are copied to `WS-SMALL`.

3. **Display Output**:
   - The program prints the values of `WS-SHORT`, `WS-LONG`, `WS-RIGHT`, and `WS-SMALL`.

### Example Output

If the input is:
- `IN-NAME`: "HelloWorld"
- `IN-NUM`: 123456

The output will be:
```
SHORT [Hell]
LONG  [HelloWorld      ]
RIGHT [World          ]
SMALL 123
```

### Notes

- **Padding and Truncation**:
  - `WS-SHORT` and `WS-LONG` are padded with spaces if the input is shorter than the field length.
  - `WS-RIGHT` is right-justified with spaces if the input is shorter than the field length.
  - `WS-SMALL` is truncated if the input is longer than the field length.

- **Justification**:
  - `WS-RIGHT` is explicitly justified to the right.

This program is useful for understanding how data is handled and transformed between different formats in COBOL, which can be crucial for porting legacy COBOL applications to modern languages like Java.