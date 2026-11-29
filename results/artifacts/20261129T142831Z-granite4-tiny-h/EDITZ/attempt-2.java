import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Main {
    public static void main(String[] args) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String line = reader.readLine();
        if (line == null || line.isEmpty()) {
            line = "";
        }
        line = line.concat("                                        ").substring(0, 11);

        char[] inAmt = new char[8];
        char[] inN = new char[3];
        System.arraycopy(line.toCharArray(), 0, inAmt, 0, 8);
        System.arraycopy(line.toCharArray(), 8, inN, 0, 3);

        BigDecimal inAmtBd = new BigDecimal(inAmt);
        int inNInt = Integer.parseInt(inN);

        BigDecimal outAmt = new BigDecimal(inAmtBd);
        outAmt = outAmt.setScale(2, RoundingMode.HALF_UP);
        String outAmT = outAmt.stripTrailingZeros().toPlainString();

        int outN = inNInt;
        String outNStr = String.format("%03d", outN);

        String outBlank = String.format("%3s", inNInt);

        BigDecimal outStarsBd = new BigDecimal(inAmtBd);
        outStarsBd = outStarsBd.setScale(2, RoundingMode.HALF_UP);
        String outStars = String.format("***,%09.2f", outStarsBd).replace(',', '.').stripTrailingZeros().toPlainString();

        System.out.println("AMOUNT [" + outAmT + "]");
        System.out.println("COUNT  [" + outNStr + "]");
        System.out.println("BLANK  [" + outBlank + "]");
        System.out.println("STARS  [" + outStars + "]");
        System.out.println();
    }
}
