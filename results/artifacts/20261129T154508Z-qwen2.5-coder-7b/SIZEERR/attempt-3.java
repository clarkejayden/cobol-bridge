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

        String inA = line.substring(0, 3).trim();
        String inB = line.substring(3, 6).trim();

        BigDecimal inAValue = new BigDecimal(inA.isEmpty() ? "0" : inA);
        BigDecimal inBValue = new BigDecimal(inB.isEmpty() ? "0" : inB);

        BigDecimal wsSum = BigDecimal.ZERO;
        BigDecimal wsProd = BigDecimal.ZERO;
        String outN = "";

        try {
            wsSum = inAValue.add(inBValue);
            System.out.println("SUM OK");
        } catch (ArithmeticException e) {
            System.out.println("SUM OVERFLOW");
        }

        try {
            wsProd = inAValue.multiply(inBValue);
            System.out.println("PRODUCT OK");
        } catch (ArithmeticException e) {
            System.out.println("PRODUCT OVERFLOW");
        }

        outN = wsSum.toPlainString().length() > 4 ? wsSum.toPlainString() : String.format("%4s", wsSum.toPlainString()).replace(' ', '0');
        System.out.println("SUM     " + outN);

        outN = wsProd.toPlainString().length() > 4 ? wsProd.toPlainString() : String.format("%4s", wsProd.toPlainString()).replace(' ', '0');
        System.out.println("PRODUCT " + outN);
    }
}
