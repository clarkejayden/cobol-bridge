import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();
        while (line.length() < 10) {
            line += " ";
        }
        String inA = line.substring(0, 7).trim();
        String inB = line.substring(7, 10).trim();

        BigDecimal IN_A = new BigDecimal(inA);
        BigDecimal IN_B = new BigDecimal(inB);

        BigDecimal WS_TRUNC = IN_A.multiply(new BigDecimal("1.075")).setScale(2, RoundingMode.DOWN);
        BigDecimal WS_ROUND = IN_A.multiply(new BigDecimal("1.075")).setScale(2, RoundingMode.HALF_UP);

        BigDecimal WS_DIV_T = IN_B.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO : IN_A.divide(IN_B, 20, RoundingMode.DOWN).setScale(2, RoundingMode.DOWN);
        BigDecimal WS_DIV_R = IN_B.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO : IN_A.divide(IN_B, 20, RoundingMode.HALF_UP).setScale(2, RoundingMode.HALF_UP);

        System.out.println("TAXED TRUNCATED " + format(WS_TRUNC, 2));
        System.out.println("TAXED ROUNDED   " + format(WS_ROUND, 2));

        if (IN_B.compareTo(BigDecimal.ZERO) == 0) {
            System.out.println("DIVIDE BY ZERO");
        } else {
            System.out.println("RATIO TRUNCATED " + format(WS_DIV_T, 2));
            System.out.println("RATIO ROUNDED   " + format(WS_DIV_R, 2));
        }
    }

    private static String format(BigDecimal number, int scale) {
        return String.format("%." + scale + "f", number.stripTrailingZeros());
    }
}
