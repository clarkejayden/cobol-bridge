import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

public class Main {

    public static void main(String[] args) throws Exception {
        // Read one line from standard input, pad with spaces to ensure record length of 6
        String line = new java.io.BufferedReader(
                new java.io.InputStreamReader(System.in)).readLine();
        if (line == null) line = "";

        // Pad input to ensure record length of 6 characters
        line = line.substring(0, 6).trim();

        // Convert input strings to BigDecimal with scale 0
        BigDecimal inA = new BigDecimal(line.substring(0, 3));
        BigDecimal inB = new BigDecimal(line.substring(3, 6));

        // Perform addition and handle potential overflow
        BigDecimal sum = inA.add(inB);
        String sumDisplay = sum.toString();
        if (sum.compareTo(BigDecimal.ZERO) == 0) {
            System.out.println("SUM OK");
        } else {
            System.out.println("SUM OVERFLOW");
        }

        // Perform multiplication and handle potential overflow
        BigDecimal product = inA.multiply(inB);
        String productDisplay = product.toString();
        if (product.compareTo(BigDecimal.ZERO) == 0) {
            System.out.println("PRODUCT OK");
        } else {
            System.out.println("PRODUCT OVERFLOW");
        }

        // Prepare output for sum
        String outN = sum.toString();
        System.out.println("SUM     " + outN);

        // Prepare output for product
        outN = product.toString();
        System.out.println("PRODUCT " + outN);
    }
}
