import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {
        // Read input line and pad with spaces to match the record length (43 characters)
        String line = new java.io.BufferedReader(
                new java.io.InputStreamReader(System.in)).readLine();
        if (line == null || line.isEmpty()) {
            line = java.util.StringJoiner.join(" ", 43);
        }

        // Declare variables for each field with appropriate types
        String inCustomer = line.substring(0, 8).trim();
        String inClass = line.substring(8, 9).trim();
        int inQty1 = Integer.parseInt(line.substring(9, 12).trim());
        BigDecimal inPrice1 = new BigDecimal(line.substring(12, 18).trim()).setScale(2, RoundingMode.HALF_UP);
        int inQty2 = Integer.parseInt(line.substring(21, 24).trim());
        BigDecimal inPrice2 = new BigDecimal(line.substring(24, 30).trim()).setScale(2, RoundingMode.HALF_UP);
        int inQty3 = Integer.parseInt(line.substring(33, 36).trim());
        BigDecimal inPrice3 = new BigDecimal(line.substring(36, 42).trim()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal inCredit = new BigDecimal(line.substring(42, 47).trim()).setScale(2, RoundingMode.HALF_UP);

        // Initialize working storage variables
        int wsI = 0;
        BigDecimal wsLineAmt = BigDecimal.ZERO;
        BigDecimal wsGross = BigDecimal.ZERO;
        BigDecimal wsDiscPct = BigDecimal.ZERO;
        BigDecimal wsDiscount = BigDecimal.ZERO;
        BigDecimal wsTax = BigDecimal.ZERO;
        BigDecimal wsDue = BigDecimal.ZERO;

        // Perform calculations for each line item
        for (wsI = 1; wsI <= 3; wsI++) {
            if (inQty(wsI) > 0) {
                wsLineAmt = inQty(wsI) * inPrice(wsI);
                wsGross = wsGross.add(wsLineAmt);
                // Display formatted line item details
                System.out.printf("%-5s%3d %3d X $%-6.2f = $%-12.2f\n",
                        "LINE", wsI, inQty(wsI), inPrice(wsI), wsLineAmt);
            }
        }

        // Determine discount percentage based on customer class
        switch (inClass) {
            case "T":
                wsDiscPct = new BigDecimal("0.15");
                break;
            case "S":
                wsDiscPct = new BigDecimal("0.25");
                break;
            default:
                wsDiscPct = BigDecimal.ZERO;
        }

        // Calculate discount amount and tax amount
        wsDiscount = wsGross.multiply(wsDiscPct).setScale(2, RoundingMode.HALF_UP);
        wsTax = (wsGross.subtract(wsDiscount)).multiply(new BigDecimal("0.0825")).setScale(2, RoundingMode.HALF_UP);
        wsDue = wsGross.subtract(wsDiscount).add(wsTax).subtract(inCredit);

        // Display formatted monetary values
        System.out.printf("GROSS     %,20.2f\n", wsGross);
        System.out.printf("DISCOUNT  %,20.2f\n", wsDiscount);
        System.out.printf("TAX       %,20.2f\n", wsTax);
        System.out.printf("CREDIT    %,20.2f\n", inCredit);
        System.out.printf("DUE       %,20.2f\n", wsDue);
    }

    // Helper methods to access quantity and price based on line index
    private static int inQty(int wsI) {
        return wsI == 1 ? inQty1 : (wsI == 2 ? inQty2 : inQty3);
    }

    private static BigDecimal inPrice(int wsI) {
        return wsI == 1 ? inPrice1 : (wsI == 2 ? inPrice2 : inPrice3);
    }
}
