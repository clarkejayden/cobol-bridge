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

        System.out.println("QTY   " + String.format("%04d", inQty.intValue()));
        System.out.println("PRICE " + String.format("%03d.%02d", inPrice.intValue(), inPrice.remainder(BigDecimal.ONE).multiply(new BigDecimal("100")).intValue()));
        System.out.println("TOTAL " + String.format("%07d.%02d", wsTotal.intValue(), wsTotal.remainder(BigDecimal.ONE).multiply(new BigDecimal("100")).intValue()));
        System.out.println("COUNT " + String.format("%02d", wsCount));
    }
}
