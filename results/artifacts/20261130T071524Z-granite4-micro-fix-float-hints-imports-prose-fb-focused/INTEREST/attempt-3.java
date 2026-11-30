```java
```java
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {
        // Read one line from standard input, pad with spaces to the record length (17)
        String line = new Scanner(System.in).useDelimiter("\\s*$").next();
        if (line.length() < 17) {
            line = line + "                ";
        }

        // Define offsets and field widths
        int offsetPrincipal = 0, widthPrincipal = 9;
        int offsetRate = 9, widthRate = 6;
        int offsetYears = 15, widthYears = 2;

        // Slice fields
        String principalStr = line.substring(offsetPrincipal, offsetPrincipal + widthPrincipal);
        String rateStr = line.substring(offsetRate, offsetRate + widthRate);
        String yearsStr = line.substring(offsetYears, offsetYears + widthYears);

        // Convert fields to BigDecimal with specified scales
        BigDecimal inPrincipal = new BigDecimal(principalStr);
        BigDecimal inRate = new BigDecimal(rateStr);
        int inYears = Integer.parseInt(yearsStr);

        // Initialize variables for simple and compound interest
        BigDecimal wsSimple = BigDecimal.ZERO;
        BigDecimal wsBalance = inPrincipal;
        BigDecimal wsInterest = BigDecimal.ZERO;
        int wsYear = 0;
        boolean overflowFlag = false;

        // Calculate simple interest
        wsSimple = inPrincipal.multiply(inRate).divide(BigDecimal.valueOf(100), 11, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(inYears));

        // Display simple interest
        System.out.println("PRINCIPAL " + wsSimple.setScale(2, RoundingMode.HALF_UP));

        // Move simple interest to balance
        wsBalance = wsSimple;

        // Calculate compound interest for each year
        for (wsYear = 1; wsYear <= inYears || overflowFlag; wsYear++) {
            wsInterest = wsBalance.multiply(inRate).divide(BigDecimal.valueOf(100), 11, RoundingMode.HALF_UP);

            // Check for overflow when adding interest to balance
            try {
                wsBalance = wsBalance.add(wsInterest);
            } catch (ArithmeticException e) {
                overflowFlag = true;
                break;
            }

            // Display balance for each year
            System.out.println("YEAR " + wsYear + "   " + wsBalance.setScale(2, RoundingMode.HALF_UP));
        }

        // Display final compound balance
        System.out.println("COMPOUND  " + wsBalance.setScale(2, RoundingMode.HALF_UP));

        // Display rate
        System.out.println("RATE      " + inRate.setScale(4, RoundingMode.HALF_UP) + "%");
    }
}
```