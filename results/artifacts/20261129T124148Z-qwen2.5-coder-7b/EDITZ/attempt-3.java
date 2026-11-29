import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();
        while (line.length() < 11) {
            line += " ";
        }
        scanner.close();

        String inAmtStr = line.substring(0, 8).trim();
        String inNStr = line.substring(8, 11).trim();

        BigDecimal inAmt = new BigDecimal(inAmtStr).setScale(2, RoundingMode.HALF_UP);
        int inN = Integer.parseInt(inNStr);

        String outAmt = formatAmount(inAmt);
        String outN = formatCount(inN);
        String outBlank = formatCount(inN, true);
        String outStars = formatAmount(inAmt, true);

        System.out.println("AMOUNT [" + outAmt + "]");
        System.out.println("COUNT  [" + outN + "]");
        System.out.println("BLANK  [" + outBlank + "]");
        System.out.println("STARS  [" + outStars + "]");
    }

    private static String formatAmount(BigDecimal amount) {
        String formatted = amount.toPlainString().replace('.', ',');
        int length = formatted.length();
        if (length < 6) {
            formatted = "0".repeat(6 - length) + formatted;
        }
        if (formatted.charAt(0) == '-') {
            formatted = formatted.replace('-', '*');
        }
        return formatted + ".00";
    }

    private static String formatAmount(BigDecimal amount, boolean leadingAsterisks) {
        String formatted = amount.toPlainString().replace('.', ',');
        int length = formatted.length();
        if (length < 6) {
            formatted = "0".repeat(6 - length) + formatted;
        }
        if (leadingAsterisks) {
            formatted = formatted.replace('-', '*');
        }
        return formatted + ".00";
    }

    private static String formatCount(int count) {
        return String.format("%03d", count);
    }

    private static String formatCount(int count, boolean leadingSpaces) {
        return leadingSpaces ? String.format("%3d", count) : String.format("%03d", count);
    }
}
