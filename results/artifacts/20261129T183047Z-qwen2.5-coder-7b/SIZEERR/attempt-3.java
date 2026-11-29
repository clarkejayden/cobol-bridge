import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();
        while (line.length() < 6) {
            line += " ";
        }
        scanner.close();

        String inA = line.substring(0, 3);
        String inB = line.substring(3, 6);

        BigDecimal inAValue = new BigDecimal(inA);
        BigDecimal inBValue = new BigDecimal(inB);

        BigDecimal wsSum = BigDecimal.ZERO;
        BigDecimal wsProd = BigDecimal.ZERO;
        String outN = "";

        try {
            wsSum = inAValue.add(inBValue);
            if (wsSum.scale() > 3) {
                System.out.println("SUM OVERFLOW");
                System.exit(0);
            }
            System.out.println("SUM OK");
        } catch (ArithmeticException e) {
            System.out.println("SUM OVERFLOW");
            System.exit(0);
        }

        try {
            wsProd = inAValue.multiply(inBValue);
            if (wsProd.scale() > 4) {
                System.out.println("PRODUCT OVERFLOW");
                System.exit(0);
            }
            System.out.println("PRODUCT OK");
        } catch (ArithmeticException e) {
            System.out.println("PRODUCT OVERFLOW");
            System.exit(0);
        }

        outN = wsSum.toPlainString().length() < 4 ? "0".repeat(4 - wsSum.toPlainString().length()) + wsSum.toPlainString() : wsSum.toPlainString();
        System.out.println("SUM     " + outN);

        outN = wsProd.toPlainString().length() < 4 ? "0".repeat(4 - wsProd.toPlainString().length()) + wsProd.toPlainString() : wsProd.toPlainString();
        System.out.println("PRODUCT " + outN);
    }
}
