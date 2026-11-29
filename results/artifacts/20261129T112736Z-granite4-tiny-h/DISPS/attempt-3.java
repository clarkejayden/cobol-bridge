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

        BigDecimal units = new BigDecimal("-7");

        System.out.print("A     ");
        System.out.printf("%1$-" + inA.length + "s", new BigDecimal(inA).stripTrailingZeros());
        System.out.println();

        System.out.print("B     ");
        System.out.printf("%1$-" + inB.length + "s", new BigDecimal(inB).stripTrailingZeros());
        System.out.println();

        System.out.print("DIFF  ");
        System.out.printf("%1$-" + diff.precision() + "." + diff.scale() + "s", diff.stripTrailingZeros());
        System.out.println();

        System.out.print("UNITS ");
        System.out.printf("%1$-" + units.precision() + "." + units.scale() + "s", units.stripTrailingZeros());
        System.out.println();

        System.out.println();
    }
}
