import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.Locale;

public class Main {

    public static void main(String[] args) throws Exception {
        // Read one line from standard input, pad with spaces to ensure record length of 9
        String line = new java.io.BufferedReader(
                new java.io.InputStreamReader(System.in)).readLine();
        if (line == null) {
            line = "         "; // empty line
        }

        // Define offsets for IN-QTY and IN-PRICE
        int qtyOffset = 0;
        int qtyLength = 4;
        int priceOffset = 4;
        int priceLength = 5;

        // Extract and parse IN-QTY (PIC 9(4))
        String qtyStr = line.substring(qtyOffset, qtyOffset + qtyLength);
        BigDecimal inQty = new BigDecimal(qtyStr);

        // Extract and parse IN-PRICE (PIC 9(3)V99)
        String priceStr = line.substring(priceOffset, priceOffset + priceLength);
        BigDecimal inPrice = new BigDecimal(priceStr);

        // Compute WS-TOTAL = IN-QTY * IN-PRICE
        BigDecimal total = inQty.multiply(inPrice);

        // Increment WS-COUNT by 1
        int count = 1;

        // Display results with correct formatting
        System.out.println("QTY   " + inQty);
        System.out.println("PRICE " + formatBigDecimal(inPrice, "000.00"));
        System.out.println("TOTAL " + total);
        System.out.println("COUNT " + count);

        // Exit normally
        System.exit(0);
    }

    // Helper method to format BigDecimal with specified pattern
    private static String formatBigDecimal(BigDecimal value, String pattern) {
        DecimalFormat decimalFormat = new DecimalFormat(pattern, Locale.US);
        decimalFormat.setRoundingMode(RoundingMode.HALF_UP);
        return decimalFormat.format(value);
    }
}
