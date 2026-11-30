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

        int inA = (inRec[0] - '0') * 1000 + (inRec[1] - '0') * 100 + (inRec[2] - '0') * 10 + (inRec[3] - '0');
        int inB = (inRec[7] - '0') * 10 + (inRec[8] - '0');

        BigDecimal taxRate = new BigDecimal("1.075");
        BigDecimal taxedTrunc = new BigDecimal(inA).multiply(taxRate).setScale(2, RoundingMode.DOWN);
        BigDecimal taxedRound = new BigDecimal(inA).multiply(taxRate).setScale(2, RoundingMode.HALF_UP);

        System.arraycopy(taxedTrunc.stripTrailingZeros().toPlainString().toCharArray(), 0, inRec, 0, Math.min(6, taxedTrunc.stripTrailingZeros().toPlainString().length()));
        System.arraycopy(taxedRound.stripTrailingZeros().toPlainString().toCharArray(), 0, inRec, 6, Math.min(6, taxedRound.stripTrailingZeros().toPlainString().length()));

        System.out.print("TAXED TRUNCATED ");
        System.out.print(new String(inRec).trim());
        System.out.println();

        System.arraycopy(taxedRound.stripTrailingZeros().toPlainString().toCharArray(), 0, inRec, 6, Math.min(6, taxedRound.stripTrailingZeros().toPlainString().length()));
        System.out.print("TAXED ROUNDED   ");
        System.out.print(new String(inRec).trim());
        System.out.println();

        if (inB == 0) {
            System.out.print("DIVIDE BY ZERO");
        } else {
            BigDecimal ratioTrunc = new BigDecimal(inA).divide(new BigDecimal(inB), 6, RoundingMode.DOWN);
            BigDecimal ratioRound = new BigDecimal(inA).divide(new BigDecimal(inB), 6, RoundingMode.HALF_UP);

            System.arraycopy(ratioTrunc.stripTrailingZeros().toPlainString().toCharArray(), 0, inRec, 12, Math.min(6, ratioTrunc.stripTrailingZeros().toPlainString().length()));
            System.arraycopy(ratioRound.stripTrailingZeros().toPlainString().toCharArray(), 0, inRec, 18, Math.min(6, ratioRound.stripTrailingZeros().toPlainString().length()));

            System.out.print("RATIO TRUNCATED ");
            System.out.print(new String(inRec).trim());
            System.out.println();

            System.arraycopy(ratioRound.stripTrailingZeros().toPlainString().toCharArray(), 0, inRec, 24, Math.min(6, ratioRound.stripTrailingZeros().toPlainString().length()));
            System.out.print("RATIO ROUNDED   ");
            System.out.print(new String(inRec).trim());
            System.out.println();
        }

        System.out.println();
    }
}
