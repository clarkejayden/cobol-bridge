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
        BigDecimal wsShort = new BigDecimal("0");
        BigDecimal wsLong = new BigDecimal("0");
        BigDecimal wsRight = new BigDecimal("0");
        BigDecimal wsSmall = new BigDecimal("0");

        // Move IN-NAME to WS-SHORT, WS-LONG, WS-RIGHT
        wsShort = new BigDecimal(line.substring(0, 4));
        wsLong = new BigDecimal(line.substring(0, 14));
        wsRight = new BigDecimal(line.substring(0, 12));

        // Move IN-NUM to WS-SMALL
        wsSmall = new BigDecimal(line.substring(10, 16));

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
