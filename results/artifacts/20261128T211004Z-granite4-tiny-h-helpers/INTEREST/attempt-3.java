import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Main {
    public static void main(String[] args) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String line = reader.readLine();
        if (line == null) line = "";

        String IN_PRINCIPAL = line.substring(0, 9).trim();
        String IN_RATE = line.substring(9, 15).trim();
        String IN_YEARS = line.substring(15, 17).trim();

        BigDecimal principal = Pic.num(IN_PRINCIPAL, "9(7)V99");
        BigDecimal rate = Pic.num(IN_RATE, "9(2)V9(4)");
        int years = Pic.num(IN_YEARS, "9(2)").intValue();

        System.out.println("PRINCIPAL " + principal);
        System.out.println("RATE      " + rate);
        System.out.println("YEARS     " + years);

        BigDecimal simple = principal.multiply(rate).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        System.out.println("SIMPLE    " + simple);

        BigDecimal balance = principal;
        boolean overflowed = false;
        for (int year = 1; year <= years && !overflowed; year++) {
            BigDecimal interest = balance.multiply(rate).divide(BigDecimal.valueOf(100), 20, RoundingMode.HALF_UP);
            balance = balance.add(interest);
            if (Pic.overflows(balance, "9(13)V99", false)) {
                overflowed = true;
            }
            System.out.println("YEAR " + year + "   " + Pic.show(balance, "9(13)V99"));
        }
        System.out.println("COMPOUND  " + balance);

        System.exit(0);
    }

    static class Pic {
        private static final BigDecimal BIG_ZERO = BigDecimal.ZERO;
        private static final BigDecimal BIG_ONE = BigDecimal.ONE;

        private Pic() {}

        static BigDecimal num(String text, String pic) {
            if (text == null) text = "";
            BigDecimal value = new BigDecimal(text.replaceAll("[^\\d.-]", ""));
            int scale = pic.indexOf('.') == -1 ? 0 : pic.indexOf('.');
            return value.setScale(scale, RoundingMode.HALF_UP);
        }

        static BigDecimal fit(BigDecimal v, String pic) {
            int scale = pic.indexOf('.') == -1 ? 0 : pic.indexOf('.');
            return v.setScale(scale, RoundingMode.HALF_UP);
        }

        static boolean overflows(BigDecimal v, String pic, boolean rounded) {
            int scale = pic.indexOf('.') == -1 ? 0 : pic.indexOf('.');
            BigDecimal temp = Pic.fit(v, pic);
            return temp.compareTo(Pic.num(pic.substring(0, pic.indexOf('V') == -1 ? pic.length() : pic.indexOf('V')), pic)) == 1;
        }

        static String show(BigDecimal v, String pic) {
            if (v == null) v = BIG_ZERO;
            boolean negative = v.signum() == -1;
            v = v.abs();
            String result = String.format(pic.replace('V', '.').replace(',', ' ').replace('-', ' ').replace('+', ' '), v);
            if (negative) result = "-" + result;
            return result;
        }

        static String show(long v, String pic) {
            String result = String.format(pic.replace('V', '.').replace(',', ' ').replace('-', ' ').replace('+', ' '), BigDecimal.valueOf(v));
            return result;
        }

        static String show(String s, String pic) {
            return String.format(pic.replace('V', '.').replace(',', ' ').replace('-', ' ').replace('+', ' '), new BigDecimal(s));
        }
    }
}
