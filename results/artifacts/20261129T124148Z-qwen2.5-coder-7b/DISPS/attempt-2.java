import java.math.BigDecimal;
import java.math.RoundingMode;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class Main {
    public static void main(String[] args) throws Exception {
        String line = new BufferedReader(new InputStreamReader(System.in)).readLine();
        if (line == null) {
            line = "";
        }
        line = line + "                    ".substring(0, 16 - line.length());

        BigDecimal IN_A = new BigDecimal(line.substring(0, 8).trim());
        BigDecimal IN_B = new BigDecimal(line.substring(8, 16).trim());

        BigDecimal WS_DIFF = IN_A.subtract(IN_B, new MathContext(8, RoundingMode.HALF_UP));
        BigDecimal WS_UNITS = new BigDecimal("-7");

        System.out.println("A     " + IN_A);
        System.out.println("B     " + IN_B);
        System.out.println("DIFF  " + WS_DIFF);
        System.out.println("UNITS " + WS_UNITS);
    }
}
