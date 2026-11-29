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
        char[] inQty = line.substring(0, 4).toCharArray();
        char[] inPrice = line.substring(4, 9).toCharArray();

        int qty = 0;
        for (char c : inQty) {
            if (c >= '0' && c <= '9') {
                qty = qty * 10 + (c - '0');
            }
        }

        int price = 0;
        for (char c : inPrice) {
            if (c >= '0' && c <= '9') {
                price = price * 10 + (c - '0');
            }
        }

        BigDecimal total = BigDecimal.valueOf(qty).multiply(BigDecimal.valueOf(price));
        int count = 1;

        System.out.println("QTY   " + new String(inQty).trim());
        System.out.println("PRICE " + new String(inPrice).trim());
        System.out.println("TOTAL " + total.setScale(2, RoundingMode.HALF_UP));
        System.out.println("COUNT " + count);
    }
}
