This COBOL program processes an input record containing a line of text, splits it into three fields based on commas, and then displays the fields and the number of fields.

### Data Layout:
- **Input Record (`IN-REC`)**:
  - **Field (`IN-LINE`)**: A fixed-length string of 30 characters. It can contain up to three comma-separated values.
  - **Condition Name (`SAMPLE-LINE`)**: Defines possible values for `IN-LINE`, including "AB,CD,EF", "ONE,,THREE", "X,Y,Z,W", and "NO COMMAS HERE".

- **Working Fields**:
  - **Field (`WS-A`, `WS-B`, `WS-C`)**: Each is a fixed-length string of 8 characters.
  - **Field (`WS-N`)**: An integer initialized to 0. It will tally the number of fields created during the `UNSTRING` operation.

### Business Logic:
1. **Accept Input**: The program reads the input record into `IN-REC`.
2. **Initialize Working Fields**: `WS-A`, `WS-B`, and `WS-C` are cleared to spaces.
3. **Unstring Operation**: The `UNSTRING` command splits `IN-LINE` into three parts based on commas. Each part is stored in `WS-A`, `WS-B`, and `WS-C` respectively. The number of parts created is tallied in `WS-N`.
4. **Display Results**: The program prints the values of `WS-A`, `WS-B`, and `WS-C`, followed by the total number of fields (`WS-N`).

### Output:
The program will print the values of `WS-A`, `WS-B`, and `WS-C`, and the total number of fields. The exact output depends on the value of `IN-LINE`:

- For "AB,CD,EF":
  ```
  A [AB]
  B [CD]
  C [EF]
  FIELDS 3
  ```

- For "ONE,,THREE":
  ```
  A [ONE]
  B []
  C [THREE]
  FIELDS 3
  ```

- For "X,Y,Z,W":
  ```
  A [X]
  B [Y]
  C [Z]
  FIELDS 4
  ```

- For "NO COMMAS HERE":
  ```
  A [NO COMMAS HERE]
  B []
  C []
  FIELDS 1
  ```

This program is designed to handle lines with up to three comma-separated values and correctly display them along with the count of fields.