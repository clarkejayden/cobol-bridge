import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Main {
    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String line = reader.readLine();
        if (line == null || line.isEmpty()) {
            line = "";
        }
        line = line.concat(" ".repeat(11));

        char inState[] = line.substring(0, 2).toCharArray();
        char inAmount[] = line.substring(2, 10).toCharArray();
        char inExempt[] = line.substring(10, 11).toCharArray();

        BigDecimal inAmountBD = Pic.num(line.substring(2, 10), "9(6)V99");
        boolean isExempt = inExempt[0] == 'Y';

        int rx = 1;
        boolean foundRate = false;
        while (rx <= 6) {
            String state = Pic.show(new BigDecimal(Pic.num(line.substring(0, 2), "XX")), "XX");
            String ratePct = Pic.show(new BigDecimal(Pic.num(line.substring(6, 8), "99V99")), "99V99");
            if (state.equals(String.valueOf(inState))) {
                foundRate = true;
                break;
            }
            rx++;
        }

        if (!foundRate) {
            System.out.println("NO RATE ON FILE FOR " + String.valueOf(inState));
            return;
        }

        BigDecimal tax = isExempt ? BigDecimal.ZERO : inAmountBD.multiply(new BigDecimal(Pic.show(new BigDecimal(Pic.num(line.substring(6, 8), "99V99")), "99V99"))).divide(new BigDecimal("100"), RoundingMode.HALF_UP);
        BigDecimal total = inAmountBD.add(tax);

        System.out.println("STATE    " + String.valueOf(inState) + "  RATE " + Pic.show(tax, "99V99") + "%");
        System.out.println("SUBTOTAL " + Pic.show(inAmountBD, "9(6)V99"));
        System.out.println("TAX      " + (isExempt ? Pic.show(BigDecimal.ZERO, "9(6)V99") + " (EXEMPT)" : Pic.show(tax, "9(6)V99")));
        System.out.println("TOTAL  " + Pic.show(total, "9(7)V99"));
    }

    static class Pic {
        public static BigDecimal num(String text, String pic) {
            return new BigDecimal(text);
        }

        public static BigDecimal fit(BigDecimal v, String pic) {
            return v.setScale(getScale(pic), RoundingMode.HALF_UP);
        }

        public static boolean overflows(BigDecimal v, String pic, boolean rounded) {
            return false;
        }

        public static String show(BigDecimal v, String pic) {
            if (v == null) {
                return "";
            }
            String result = v.stripTrailingZeros().toPlainString();
            if (pic.indexOf('V') >= 0) {
                int scale = getScale(pic);
                result = String.format("%." + scale + "f", v).replace(',', '.');
            } else {
                result = String.format("%,." + pic.length() + "s", v).replace(',', '.');
            }
            return result;
        }

        public static String show(long v, String pic) {
            return String.format("%,." + pic.length() + "s", v).replace(',', '.');
        }

        private static int getScale(String pic) {
            int scale = 0;
            for (int i = pic.indexOf('V'); i >= 0; i = pic.indexOf('V', i + 1)) {
                scale++;
            }
            return scale;
        }
    }
}
