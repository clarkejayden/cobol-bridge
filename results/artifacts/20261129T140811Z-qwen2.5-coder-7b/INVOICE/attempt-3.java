import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();
        while (line.length() < 43) {
            line += " ";
        }
        scanner.close();

        String inCustomer = line.substring(0, 8);
        String inClass = line.substring(8, 9);
        BigDecimal inQty1 = new BigDecimal(line.substring(9, 12)).setScale(0, RoundingMode.DOWN);
        BigDecimal inPrice1 = new BigDecimal(line.substring(12, 18)).setScale(2, RoundingMode.DOWN);
        BigDecimal inQty2 = new BigDecimal(line.substring(18, 21)).setScale(0, RoundingMode.DOWN);
        BigDecimal inPrice2 = new BigDecimal(line.substring(21, 27)).setScale(2, RoundingMode.DOWN);
        BigDecimal inQty3 = new BigDecimal(line.substring(27, 30)).setScale(0, RoundingMode.DOWN);
        BigDecimal inPrice3 = new BigDecimal(line.substring(30, 36)).setScale(2, RoundingMode.DOWN);
        BigDecimal inCredit = new BigDecimal(line.substring(36, 43)).setScale(2, RoundingMode.DOWN);

        BigDecimal wsGross = BigDecimal.ZERO;
        BigDecimal wsDiscount = BigDecimal.ZERO;
        BigDecimal wsTax = BigDecimal.ZERO;
        BigDecimal wsDue = BigDecimal.ZERO;

        for (int i = 1; i <= 3; i++) {
            BigDecimal inQty = i == 1 ? inQty1 : i == 2 ? inQty2 : inQty3;
            BigDecimal inPrice = i == 1 ? inPrice1 : i == 2 ? inPrice2 : inPrice3;
            if (inQty.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal wsLineAmt = inQty.multiply(inPrice).setScale(2, RoundingMode.HALF_UP);
                wsGross = wsGross.add(wsLineAmt).setScale(2, RoundingMode.HALF_UP);
            }
        }

        BigDecimal wsDiscPct;
        if (inClass.equals("T")) {
            wsDiscPct = new BigDecimal("0.15");
        } else if (inClass.equals("S")) {
            wsDiscPct = new BigDecimal("0.25");
        } else {
            wsDiscPct = BigDecimal.ZERO;
        }

        wsDiscount = wsGross.multiply(wsDiscPct).setScale(2, RoundingMode.HALF_UP);
        wsTax = (wsGross.subtract(wsDiscount)).multiply(new BigDecimal("0.0825")).setScale(2, RoundingMode.HALF_UP);
        wsDue = wsGross.subtract(wsDiscount).add(wsTax).subtract(inCredit).setScale(2, RoundingMode.HALF_UP);

        System.out.println("INVOICE FOR " + inCustomer);
        for (int i = 1; i <= 3; i++) {
            BigDecimal inQty = i == 1 ? inQty1 : i == 2 ? inQty2 : inQty3;
            BigDecimal inPrice = i == 1 ? inPrice1 : i == 2 ? inPrice2 : inPrice3;
            if (inQty.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal wsLineAmt = inQty.multiply(inPrice).setScale(2, RoundingMode.HALF_UP);
                System.out.printf("LINE %d X %d = %s = %s%n", i, inQty, inPrice, wsLineAmt);
            }
        }
        System.out.printf("GROSS     %s%n", String.format("%,2.2f", wsGross));
        System.out.printf("DISCOUNT  %s%n", String.format("%,2.2f", wsDiscount));
        System.out.printf("TAX       %s%n", String.format("%,2.2f", wsTax));
        System.out.printf("CREDIT    %s%n", String.format("%,2.2f", inCredit));
        System.out.printf("DUE       %s%n", String.format("%,2.2f", wsDue));
    }
}
