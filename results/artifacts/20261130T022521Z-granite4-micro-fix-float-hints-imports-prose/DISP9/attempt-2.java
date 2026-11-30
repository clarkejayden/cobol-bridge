import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class Main {

    public static void main(String[] args) throws Exception {
        // Read one line from standard input, pad with spaces to ensure record length of 9
        Scanner scanner = new Scanner(new BufferedReader(new InputStreamReader(System.in)));
        String line = scanner.nextLine();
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
        BigDecimal total = inQty.multiply(inPrice).setScale(5, RoundingMode.HALF_UP);

        // Increment WS-COUNT by 1
        int count = 1;

        // Display results
        System.out.println("QTY   " + inQty);
        System.out.println("PRICE " + inPrice);
        System.out.println("TOTAL " + total);
        System.out.println("COUNT " + count);

        // Exit normally
        System.exit(0);
    }
}
