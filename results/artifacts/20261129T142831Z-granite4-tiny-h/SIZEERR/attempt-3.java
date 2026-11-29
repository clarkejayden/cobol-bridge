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
        line = line.concat("          "); // pad to record length
        char[] inRec = line.toCharArray();

        char inA = inRec[0];
        char inB = inRec[3];

        BigDecimal wsSum = new BigDecimal(inA - '0')
                .add(new BigDecimal(inB - '0'));
        if (wsSum.scale() > 3) {
            System.out.println("SUM OVERFLOW");
        } else {
            System.out.println("SUM OK");
        }

        BigDecimal wsProd = new BigDecimal(inA - '0')
                .multiply(new BigDecimal(inB - '0'));
        if (wsProd.scale() > 4) {
            System.out.println("PRODUCT OVERFLOW");
        }

        String outN = String.format("%04d", wsSum.stripTrailingZeros().movePointRight(2).intValue());
        System.out.println("SUM     " + outN);

        outN = String.format("%04d", wsProd.stripTrailingZeros().movePointRight(2).intValue());
        System.out.println("PRODUCT " + outN);

        reader.close();
    }
}
