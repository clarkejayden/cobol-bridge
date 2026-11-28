import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Main {
    public static void main(String[] args) throws IOException {
        String line = new BufferedReader(new InputStreamReader(System.in)).readLine();
        if (line == null || line.isEmpty()) {
            line = "";
        }
        line = line.concat(" ".repeat(93 - line.length()));

        String inWarehouse = line.substring(0, 3);
        String sku1 = line.substring(3, 8);
        String qty1 = line.substring(8, 12);
        String cost1 = line.substring(12, 16);
        String sku2 = line.substring(18, 23);
        String qty2 = line.substring(23, 27);
        String cost2 = line.substring(27, 31);
        String sku3 = line.substring(33, 38);
        String qty3 = line.substring(38, 42);
        String cost3 = line.substring(42, 46);
        String sku4 = line.substring(48, 53);
        String qty4 = line.substring(53, 57);
        String cost4 = line.substring(57, 61);
        String sku5 = line.substring(63, 68);
        String qty5 = line.substring(68, 72);
        String cost5 = line.substring(72, 76);
        String sku6 = line.substring(78, 83);
        String qty6 = line.substring(83, 87);
        String cost6 = line.substring(87, 91);

        BigDecimal totalValue = BigDecimal.ZERO;
        BigDecimal totalQty = BigDecimal.ZERO;
        BigDecimal maxValue = BigDecimal.ZERO;
        int maxIdx = 1;
        int reorderCount = 0;
        BigDecimal avgCost = BigDecimal.ZERO;

        for (int i = 1; i <= 6; i++) {
            BigDecimal value;
            switch (i) {
                case 1:
                    value = new BigDecimal(qty1).multiply(new BigDecimal(cost1));
                    break;
                case 2:
                    value = new BigDecimal(qty2).multiply(new BigDecimal(cost2));
                    break;
                case 3:
                    value = new BigDecimal(qty3).multiply(new BigDecimal(cost3));
                    break;
                case 4:
                    value = new BigDecimal(qty4).multiply(new BigDecimal(cost4));
                    break;
                case 5:
                    value = new BigDecimal(qty5).multiply(new BigDecimal(cost5));
                    break;
                case 6:
                    value = new BigDecimal(qty6).multiply(new BigDecimal(cost6));
                    break;
                default:
                    value = BigDecimal.ZERO;
                    break;
            }
            totalValue = totalValue.add(value);
            totalQty = totalQty.add(new BigDecimal(qty1).add(new BigDecimal(qty2).add(new BigDecimal(qty3).add(new BigDecimal(qty4).add(new BigDecimal(qty5).add(new BigDecimal(qty6)))))));
            if (i == 1 || value.compareTo(maxValue) > 0) {
                maxValue = value;
                maxIdx = i;
            }
            if ("REORDER".equals(getFlag(qty1, qty2, qty3, qty4, qty5, qty6))) {
                reorderCount++;
            }
            String sku = i == 1 ? sku1 : i == 2 ? sku2 : i == 3 ? sku3 : i == 4 ? sku4 : i == 5 ? sku5 : sku6;
            String qty = i == 1 ? qty1 : i == 2 ? qty2 : i == 3 ? qty3 : i == 4 ? qty4 : i == 5 ? qty5 : qty6;
            String cost = i == 1 ? cost1 : i == 2 ? cost2 : i == 3 ? cost3 : i == 4 ? cost4 : i == 5 ? cost5 : cost6;
            String line = String.format("%-5s %-2s %-6s %-2s %-6s %-2s %-6s %-2s %-6s %-2s %-6s %-2s %-6s %-2s %-7s",
                    sku, " ", qty, " ", cost, " ", value, " ", " ", getFlag(qty1, qty2, qty3, qty4, qty5, qty6), reorderCount);
            System.out.println(line);
        }

        if (totalQty.compareTo(BigDecimal.ZERO) > 0) {
            avgCost = totalValue.divide(totalQty, 2, RoundingMode.HALF_UP);
        }
        String totalValueStr = formatNumeric(totalValue, "ZZ,ZZZ,ZZ9.99");
        String qtyStr = formatNumeric(totalQty, "ZZZ,ZZ9");
        String avgStr = formatNumeric(avgCost, "Z,ZZ9.99");
        System.out.println("TOTAL VALUE    " + totalValueStr);
        System.out.println("TOTAL UNITS    " + qtyStr);
        System.out.println("AVG UNIT COST  " + avgStr);
    }

    private static String formatNumeric(BigDecimal value, String pic) {
        return Pic.show(value, pic);
    }

    private static String getFlag(String... quan) {
        for (String qty : quan) {
            if (new BigDecimal(qty).compareTo(BigDecimal.ZERO) < 100) {
                return "REORDER";
            }
        }
        return "   ";
    }
}

class Pic {
    public static BigDecimal num(String text, String pic) {
        return new BigDecimal(text);
    }

    public static BigDecimal fit(BigDecimal v, String pic) {
        return v.setScale(scale(pic), RoundingMode.HALF_UP);
    }

    public static BigDecimal fit(BigDecimal v, String pic, boolean rounded) {
        return rounded ? v.setScale(scale(pic), RoundingMode.HALF_UP) : v.setScale(scale(pic));
    }

    public static boolean overflows(BigDecimal v, String pic, boolean rounded) {
        return v.scale() > scale(pic);
    }

    public static String show(BigDecimal v, String pic) {
        return v.stripTrailingZeros().toPlainString().replace(' ', '0').replace(',', ' ');
    }

    public static String show(long v, String pic) {
        return String.format("%07d", v).replace(' ', '0');
    }

    private static int scale(String pic) {
        int scale = 0;
        for (char c : pic.toCharArray()) {
            if (c == 'V') {
                scale++;
            }
        }
        return scale;
    }
}
