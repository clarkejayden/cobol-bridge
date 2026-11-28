import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Main {
    public static void main(String[] args) throws Exception {
        String line = new BufferedReader(new InputStreamReader(System.in)).readLine();
        if (line == null || line.isEmpty()) {
            line = "";
        }
        line = line.concat("                                        ").substring(0, 17);

        char[] inAmount = line.substring(0, 9).toCharArray();
        char[] inRate = line.substring(9, 14).toCharArray();
        char[] inMonths = line.substring(14, 17).toCharArray();

        BigDecimal balance = new BigDecimal(new String(inAmount));
        BigDecimal rate = new BigDecimal(new String(inRate));
        int months = Integer.parseInt(new String(inMonths));

        if (months <= 0 || months > 360) {
            System.out.println("INVALID TERM: " + months);
            return;
        }

        BigDecimal principal = balance.divide(new BigDecimal(months), 20, RoundingMode.DOWN);
        BigDecimal totalInterest = BigDecimal.ZERO;
        BigDecimal currentBalance = balance;

        System.out.println("MONTH      INTEREST     PRINCIPAL       BALANCE");
        for (int month = 1; month <= months; month++) {
            BigDecimal interest = currentBalance.multiply(rate).divide(new BigDecimal(1200), 20, RoundingMode.DOWN);
            if (month == months) {
                principal = currentBalance;
            } else {
                currentBalance = currentBalance.subtract(principal);
            }
            totalInterest = totalInterest.add(interest);
            System.out.printf("  %3d %9s %11s %11s%n", month, interest, principal, currentBalance);
        }
        System.out.printf("TOTAL INTEREST %9s%n", totalInterest);
    }
}
