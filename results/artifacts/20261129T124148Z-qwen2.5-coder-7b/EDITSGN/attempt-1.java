import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();
        while (line.length() < 8) {
            line += " ";
        }
        scanner.close();

        BigDecimal inAmt = new BigDecimal(line.substring(0, 8).trim());
        inAmt = inAmt.setScale(2, RoundingMode.HALF_UP);

        String outMinus = inAmt.signum() < 0 ? "-" + inAmt.abs().toString() : inAmt.toString();
        String outPlus = inAmt.signum() > 0 ? "+" + inAmt.toString() : inAmt.toString();
        String outTrail = inAmt.toString() + "-";
        String outCr = inAmt.toString() + "CR";
        String outDb = inAmt.toString() + "DB";
        String outFloat = inAmt.abs().setScale(2, RoundingMode.HALF_UP).toString().replace(".", "");
        String outCurr = "$$$," + inAmt.abs().setScale(2, RoundingMode.HALF_UP).toString().replace(".", ",");

        System.out.println("MINUS [" + outMinus + "]");
        System.out.println("PLUS  [" + outPlus + "]");
        System.out.println("TRAIL [" + outTrail + "]");
        System.out.println("CR    [" + outCr + "]");
        System.out.println("DB    [" + outDb + "]");
        System.out.println("FLOAT [" + outFloat + "]");
        System.out.println("CURR  [" + outCurr + "]");
    }
}
