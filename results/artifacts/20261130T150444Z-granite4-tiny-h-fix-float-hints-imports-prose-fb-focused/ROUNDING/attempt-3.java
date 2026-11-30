import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.io.InputStreamReader;

public class Main {
    public static void main(String[] args) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String line = reader.readLine();
        if (line == null || line.isEmpty()) {
            line = "";
        }
        line = line.concat("          ");
        char[] inRec = line.toCharArray();

        int inA = (inRec[0] - '0') * 1000000000 + (inRec[1] - '0') * 100000000 + (inRec[2] - '0') * 10000 + (inRec[3] - '0') * 1000;
        int inB = (inRec[7] - '0') * 100 + (inRec[8] - '0') * 10 + (inRec[9] - '0');

        BigDecimal taxRate = new BigDecimal("1.075");
        BigDecimal taxedTrunc = new BigDecimal(inA).multiply(taxRate).setScale(2, RoundingMode.DOWN);
        BigDecimal taxedRound = new BigDecimal(inA).multiply(taxRate).setScale(2, RoundingMode.HALF_UP);

        System.arraycopy(taxedTrunc.stripTrailingZeros().toPlainString().toCharArray(), 0, inRec, 0, Math.min(taxedTrunc.stripTrailingZeros().toPlainString().length(), 10));
        System.arraycopy(taxedRound.stripTrailingZeros().toPlainString().toCharArray(), 0, inRec, 10, Math.min(taxedRound.stripTrailingZeros().toPlainString().length(), 10));

        System.out.print("TAXED TRUNCATED ");
        System.out.print(new String(inRec).trim());
        System.out.println();

        System.arraycopy(taxedRound.stripTrailingZeros().toPlainString().toCharArray(), 0, inRec, 20, Math.min(taxedRound.stripTrailingZeros().toPlainString().length(), 10));
        System.out.print("TAXED ROUNDED   ");
        System.out.print(new String(inRec).trim());
        System.out.println();

        if (inB == 0) {
            System.out.print("DIVIDE BY ZERO");
        } else {
            BigDecimal ratioTrunc = new BigDecimal(inA).divide(new BigDecimal(inB), 6, RoundingMode.DOWN);
            BigDecimal ratioRound = new BigDecimal(inA).divide(new BigDecimal(inB), 6, RoundingMode.HALF_UP);

            System.arraycopy(ratioTrunc.stripTrailingZeros().toPlainString().toCharArray(), 0, inRec, 30, Math.min(ratioTrunc.stripTrailingZeros().toPlainString().length(), 10));
            System.arraycopy(ratioRound.stripTrailingZeros().toPlainString().toCharArray(), 0, inRec, 40, Math.min(ratioRound.stripTrailingZeros().toPlainString().length(), 10));

            System.out.print("RATIO TRUNCATED ");
            System.out.print(new String(inRec).trim());
            System.out.println();

            System.out.print("RATIO ROUNDED   ");
            System.out.print(new String(inRec).trim());
            System.out.println();
        }

        System.out.println();
    }
}
