import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();
        while (line.length() < 17) {
            line += " ";
        }
        scanner.close();

        BigDecimal inAmount = new BigDecimal(line.substring(0, 9)).setScale(2, RoundingMode.DOWN);
        BigDecimal inRate = new BigDecimal(line.substring(9, 14)).setScale(3, RoundingMode.DOWN);
        BigDecimal inMonths = new BigDecimal(line.substring(14, 17)).setScale(0, RoundingMode.DOWN);

        if (inMonths.compareTo(BigDecimal.ZERO) == 0 || inMonths.compareTo(new BigDecimal("360")) > 0) {
            System.out.println("INVALID TERM: " + inMonths.toPlainString());
            return;
        }

        BigDecimal wsBalance = inAmount;
        BigDecimal wsPrincipal = inAmount.divide(inMonths, 2, RoundingMode.DOWN);
        BigDecimal wsInterest = BigDecimal.ZERO;
        BigDecimal wsTotalInt = BigDecimal.ZERO;
        int wsMonth = 0;

        System.out.println("MONTH      INTEREST     PRINCIPAL       BALANCE");

        for (wsMonth = 1; wsMonth <= inMonths.intValue(); wsMonth++) {
            wsInterest = wsBalance.multiply(inRate).divide(new BigDecimal(1200), 2, RoundingMode.DOWN);
            if (wsMonth == inMonths.intValue()) {
                wsPrincipal = wsBalance;
            }
            wsBalance = wsBalance.subtract(wsPrincipal);
            wsTotalInt = wsTotalInt.add(wsInterest);

            System.out.printf("%2d %8.2f %8.2f %8.2f%n", wsMonth, wsInterest, wsPrincipal, wsBalance);
        }

        System.out.printf("TOTAL INTEREST %8.2f%n", wsTotalInt);
    }
}
