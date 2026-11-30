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

        char[] wsTrunc = new char[6];
        char[] wsRound = new char[6];
        char[] outAmt = new char[12];

        int inA = (inRec[0] - '0') * 1000 + (inRec[1] - '0') * 100 + (inRec[2] - '0') * 10 + (inRec[3] - '0');
        int inB = (inRec[7] - '0') * 10 + (inRec[8] - '0');

        BigDecimal taxRate = new BigDecimal("1.075");
        BigDecimal taxedTrunc = new BigDecimal(inA).multiply(taxRate).setScale(2, RoundingMode.DOWN);
        BigDecimal taxedRound = new BigDecimal(inA).multiply(taxRate).setScale(2, RoundingMode.HALF_UP);

        System.arraycopy(taxedTrunc.stripTrailingZeros().toPlainString().toCharArray(), 0, wsTrunc, 0, Math.min(wsTrunc.length, taxedTrunc.stripTrailingZeros().toPlainString().length()));
        System.arraycopy(taxedRound.stripTrailingZeros().toPlainString().toCharArray(), 0, wsRound, 0, Math.min(wsRound.length, taxedRound.stripTrailingZeros().toPlainString().length()));

        System.arraycopy(wsTrunc, 0, outAmt, 0, Math.min(wsTrunc.length, outAmt.length));
        System.arraycopy(wsRound, 0, outAmt, wsTrunc.length, Math.min(wsRound.length, outAmt.length - wsTrunc.length));

        System.out.print("TAXED TRUNCATED ");
        System.out.print(new String(outAmt).trim());
        System.out.println();

        System.arraycopy(wsRound, 0, outAmt, 0, Math.min(wsRound.length, outAmt.length));
        System.out.print("TAXED ROUNDED   ");
        System.out.print(new String(outAmt).trim());
        System.out.println();

        if (inB == 0) {
            System.out.print("DIVIDE BY ZERO");
        } else {
            BigDecimal ratioTrunc = new BigDecimal(inA).divide(new BigDecimal(inB), 6, RoundingMode.DOWN);
            BigDecimal ratioRound = new BigDecimal(inA).divide(new BigDecimal(inB), 6, RoundingMode.HALF_UP);

            System.arraycopy(ratioTrunc.stripTrailingZeros().toPlainString().toCharArray(), 0, outAmt, 0, Math.min(outAmt.length, ratioTrunc.stripTrailingZeros().toPlainString().length()));
            System.out.print("RATIO TRUNCATED ");
            System.out.print(new String(outAmt).trim());
            System.out.println();

            System.arraycopy(ratioRound.stripTrailingZeros().toPlainString().toCharArray(), 0, outAmt, 0, Math.min(outAmt.length, ratioRound.stripTrailingZeros().toPlainString().length()));
            System.out.print("RATIO ROUNDED   ");
            System.out.print(new String(outAmt).trim());
            System.out.println();
        }

        System.out.println();
    }
}
