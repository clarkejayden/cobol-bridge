### Explanation of the COBOL Program

#### Data Layout

- **Input Record (`IN-REC`)**:
  - `IN-ID`: A 4-character identifier.
  - `IN-QTY`: A 3-digit quantity.
  - `IN-PRICE`: A 3-digit price with 2 decimal places.

- **Output Record (`OUT-REC`)**:
  - A fixed-length record of 30 characters.

- **Working Storage**:
  - `WS-EOF`: A flag to indicate the end of file.
  - `WS-COUNT`: A counter for the number of records processed.
  - `WS-LINE`: A structure to format the output line.
    - `L-ID`: A 4-character identifier.
    - `L-QTY`: A 2-digit quantity.
    - `L-VALUE`: A 7-character value with 2 decimal places.
  - `OUT-COUNT`: A formatted count of the number of records written.

#### Business Logic

1. **Open Files**:
   - The program opens `IN-FILE` for input and `OUT-FILE` for output.

2. **Read and Process Records**:
   - The program reads records from `IN-FILE` until the end of file is reached.
   - For each record, it:
     - Moves the `IN-ID` to `L-ID`.
     - Moves the `IN-QTY` to `L-QTY`.
     - Computes the value by multiplying `IN-QTY` by `IN-PRICE` and stores it in `L-VALUE`.
     - Writes the formatted line to `OUT-FILE`.

3. **Close Files**:
   - After processing all records, the program closes both files.

4. **Display Output**:
   - The program displays the total number of records written.

#### Output

The program prints the total number of records written to the output file. For example, if 10 records are processed, it will print:

```
WRITTEN 10
```

### Java 21 Port

Here is the equivalent Java 21 code:

```java
import java.io.*;
import java.text.DecimalFormat;

public class WriteFR {
    public static void main(String[] args) {
        String inFilePath = "INFILE";
        String outFilePath = "OUTFILE";
        int count = 0;

        try (BufferedReader in = new BufferedReader(new FileReader(inFilePath));
             BufferedWriter out = new BufferedWriter(new FileWriter(outFilePath))) {

            String line;
            while ((line = in.readLine()) != null) {
                String[] parts = line.split("\\s+");
                String id = parts[0];
                int qty = Integer.parseInt(parts[1]);
                double price = Double.parseDouble(parts[2]);
                double value = qty * price;

                String formattedLine = String.format("%-4s%02d%7.2f", id, qty, value);
                out.write(formattedLine);
                out.newLine();
                count++;
            }

            System.out.println("WRITTEN " + count);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
```

This Java code reads from `INFILE`, processes each line, writes the formatted line to `OUTFILE`, and counts the number of records processed. Finally, it prints the total number of records written.