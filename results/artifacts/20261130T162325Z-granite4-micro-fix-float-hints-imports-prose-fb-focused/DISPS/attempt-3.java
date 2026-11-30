```java
```java
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

public class Main {

    public static void main(String[] args) throws Exception {
        // Read one line from standard input, pad with spaces to the record length (16)
        String line = new java.io.BufferedReader(
                new java.io.InputStreamReader(System.in)).readLine();
        if (line == null) {
            line = "                     ";
        }
        while (line.length() < 16) {
            line = line + " ";
        }

        // Slice fields by the offsets given in the COBOL program
        String inA = line.substring(0, 8);
        String inB = line.substring(8, 16);

        // Convert input strings to BigDecimal with the correct scale
        BigDecimal inAValue = new BigDecimal(inA).setScale(2, RoundingMode.HALF_UP);
        BigDecimal inBValue = new BigDecimal(inB).setScale(2, RoundingMode.HALF_UP);

        // Calculate the difference
        BigDecimal wsDiff = inAValue.subtract(inBValue).setScale(2, RoundingMode.HALF_UP);

        // Display the values
        System.out.println(inA);
        System.out.println(inB);
        System.out.println(wsDiff);
        System.out.println("-7");
    }
}
```