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

        String outAmtTrunc = taxedTrunc.stripTrailingZeros().toPlainString();
        String outAmtRound = taxedRound.stripTrailingZeros().toPlainString();

        if (outAmtTrunc.length() < 6) {
            outAmtTrunc = String.format("%-6s", outAmtTrunc);
        } else {
            outAmtTrunc = outAmtTrunc.substring(0, 6);
        }

        if (outAmtRound.length() < 6) {
            outAmtRound = String.format("%-6s", outAmtRound);
        } else {
            outAmtRound = outAmtRound.substring(0, 6);
        }

        System.out.print("TAXED TRUNCATED ");
        System.out.print(outAmtTrunc);
        System.out.println();

        System.out.print("TAXED ROUNDED   ");
        System.out.print(outAmtRound);
        System.out.println();

        if (inB == 0) {
            System.out.print("DIVIDE BY ZERO");
        } else {
            BigDecimal ratioTrunc = new BigDecimal(inA).divide(new BigDecimal(inB), 6, RoundingMode.DOWN);
            BigDecimal ratioRound = new BigDecimal(inA).divide(new BigDecimal(inB), 6, RoundingMode.HALF_UP);

            String outRatioTrunc = ratioTrunc.stripTrailingZeros().toPlainString();
            String outRatioRound = ratioRound.stripTrailingZeros().toPlainString();

            if (outRatioTrunc.length() < 6) {
                outRatioTrunc = String.format("%-6s", outRatioTrunc);
            } else {
                outRatioTrunc = outRatioTrunc.substring(0, 6);
            }

            if (outRatioRound.length() < 6) {
                outRatioRound = String.format("%-6s", outRatioRound);
            } else {
                outRatioRound = outRatioRound.substring(0, 6);
            }

            System.out.print("RATIO TRUNCATED ");
            System.out.print(outRatioTrunc);
            System.out.println();

            System.out.print("RATIO ROUNDED   ");
            System.out.print(outRatioRound);
            System.out.println();
        }

        System.out.println();
    }
}
