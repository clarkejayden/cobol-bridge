import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Main {
    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String line = reader.readLine();
        if (line == null || line.isEmpty()) {
            line = "";
        }
        line = line.concat("                                        ");
        char[] inA = line.substring(0, 8).toCharArray();
        char[] inB = line.substring(8, 16).toCharArray();

        BigDecimal inAValue = new BigDecimal(new String(inA));
        BigDecimal inBValue = new BigDecimal(new String(inB));

        BigDecimal diff = inAValue.subtract(inBValue);

        BigDecimal units = new BigDecimal(-7);

        System.out.print("A     ");
        System.out.print(new BigDecimal(inA).stripTrailingZeros());
        System.out.print(new BigDecimal(inAValue).scale() > 0 ? "." + new BigDecimal(inAValue).stripTrailingZeros().toPlainString().substring(2) : "");
        System.out.print("\nB     ");
        System.out.print(new BigDecimal(inB).stripTrailingZeros());
        System.out.print(new BigDecimal(inBValue).scale() > 0 ? "." + new BigDecimal(inBValue).stripTrailingZeros().toPlainString().substring(2) : "");
        System.out.print("\nDIFF  ");
        System.out.print(diff.stripTrailingZeros());
        System.out.print("\nUNITS ");
        System.out.print(units.stripTrailingZeros());

        System.out.println();
    }
}
