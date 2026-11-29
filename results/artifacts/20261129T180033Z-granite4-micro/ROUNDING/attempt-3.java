import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {
        // Read one line from standard input, pad with spaces to the record length (10)
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();
        scanner.close();
        if (line == null || line.length() < 10) {
            line = line + "          ";
        }

        // Define offsets for IN-A and IN-B
        int inAOffset = 0;
        int inALength = 7;
        int inBOffset = 7;
        int inBLength = 3;

        // Extract IN-A and IN-B from the input line
        String inA = line.substring(inAOffset, inAOffset + inALength);
        String inB = line.substring(inBOffset, inBOffset + inBLength);

        // Convert to BigDecimal with specified scales
        BigDecimal inAValue = new BigDecimal(inA);
        BigDecimal inBValue = new BigDecimal(inB);

        // Check if IN-B is zero (B-ZERO)
        boolean bZero = inBValue.equals(BigDecimal.ZERO);

        // Compute WS-TRUNC and WS-ROUND by multiplying IN-A by 1.075
        BigDecimal wsTrunc = inAValue.multiply(new BigDecimal("1.075"));
        BigDecimal wsRound = wsTrunc.setScale(2, RoundingMode.HALF_UP);

        // Compute WS-DIV-T and WS-DIV-R by dividing IN-A by IN-B
        BigDecimal wsDivT = inAValue.divide(inBValue, 20, RoundingMode.DOWN);
        BigDecimal wsDivR = wsDivT.setScale(2, RoundingMode.HALF_UP);

        // Prepare OUT-AMT for displaying results
        BigDecimal outAmt;

        // Display TAXED TRUNCATED and TAXED ROUNDED
        System.out.print("TAXED TRUNCATED ");
        System.out.printf("%.2f%n", wsTrunc);
        System.out.print("TAXED ROUNDED   ");
        System.out.printf("%.2f%n", wsRound);

        // Display RATIO TRUNCATED and RATIO ROUNDED if IN-B is not zero
        if (!bZero) {
            System.out.print("RATIO TRUNCATED ");
            System.out.printf("%.2f%n", wsDivT);
            System.out.print("RATIO ROUNDED   ");
            System.out.printf("%.2f%n", wsDivR);
        } else {
            System.out.println("DIVIDE BY ZERO");
        }
    }
}
