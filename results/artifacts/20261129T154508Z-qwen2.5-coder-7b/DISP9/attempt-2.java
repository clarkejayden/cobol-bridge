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
        line = line + "                ".substring(0, 9 - line.length());

        String inQtyStr = line.substring(0, 4).trim();
        String inPriceStr = line.substring(4, 9).trim();

        BigDecimal inQty = new BigDecimal(inQtyStr);
        BigDecimal inPrice = new BigDecimal(inPriceStr).setScale(2, RoundingMode.HALF_UP);

        BigDecimal wsTotal = inQty.multiply(inPrice).setScale(2, RoundingMode.HALF_UP);
        int wsCount = 1;

        System.out.println("QTY   " + inQty.toString().padStart(4, '0'));
        System.out.println("PRICE " + inPrice.toString().padStart(7, '0').replace('.', ','));
        System.out.println("TOTAL " + wsTotal.toString().padStart(7, '0').replace('.', ','));
        System.out.println("COUNT " + wsCount);
    }
}
