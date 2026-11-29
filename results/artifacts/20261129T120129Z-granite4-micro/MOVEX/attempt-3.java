import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;

public class Main {

    public static void main(String[] args) throws Exception {
        // Read one line from standard input, pad with spaces to the record length (16)
        String line = new java.io.BufferedReader(
                new java.io.InputStreamReader(System.in)).readLine();
        if (line == null) {
            line = "";
        }
        line = padRight(line, 16);

        // Declare and initialize working fields
        BigDecimal wsShort = new BigDecimal(line.substring(0, 4));
        BigDecimal wsLong = new BigDecimal(line.substring(0, 14));
        BigDecimal wsRight = new BigDecimal(line.substring(0, 12));
        BigDecimal wsSmall = new BigDecimal(line.substring(10, 16));

        // Display results
        System.out.println("SHORT [" + wsShort + "]");
        System.out.println("LONG  [" + wsLong + "]");
        System.out.println("RIGHT [" + wsRight + "]");
        System.out.println("SMALL " + wsSmall);
    }

    // Helper method to pad the input line to the specified length
    private static String padRight(String input, int length) {
        if (input.length() < length) {
            return input + " ".repeat(length - input.length());
        }
        return input;
    }
}
