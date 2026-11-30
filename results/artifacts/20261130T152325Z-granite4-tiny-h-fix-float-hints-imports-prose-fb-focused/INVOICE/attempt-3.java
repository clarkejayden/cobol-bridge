import java.io.BufferedReader;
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
        line = line.concat("                                        ");
        char[] inCustomer = line.substring(0, 8).toCharArray();
        char inClass = line.charAt(8);
        char[] inQty = line.substring(9, 12).toCharArray();
        char[] inPrice = line.substring(12, 18).toCharArray();
        char[] inQty2 = line.substring(18, 21).toCharArray();
        char[] inPrice2 = line.substring(21, 27).toCharArray();
        char[] inQty3 = line.substring(27, 30).toCharArray();
        char[] inPrice3 = line.substring(30, 36).toCharArray();
        char inCredit = line.charAt(36);
        char[] wsMoney = new char[12];
        char[] wsDiscount = new char[12];
        char[] wsTax = new char[12];
        char[] wsDue = new char[12];

        BigDecimal gross = BigDecimal.ZERO;
        BigDecimal discountPct = BigDecimal.ZERO;
        BigDecimal discount = BigDecimal.ZERO;
        BigDecimal tax = BigDecimal.ZERO;
        BigDecimal due = BigDecimal.ZERO;

        for (int i = 0; i < 3; i++) {
            int qty = (inQty[i] != ' ') ? Integer.parseInt(String.valueOf(inQty[i])) : 0;
            int price = (inPrice[i] != ' ') ? Integer.parseInt(String.valueOf(inPrice[i])) * 100 + Integer.parseInt(String.valueOf(inPrice[(i == 0 ? 1 : 0)]) * 10) : 0;
            int qty2 = (inQty2[i] != ' ') ? Integer.parseInt(String.valueOf(inQty2[i])) : 0;
            int price2 = (inPrice2[i] != ' ') ? Integer.parseInt(String.valueOf(inPrice2[i])) * 100 + Integer.parseInt(String.valueOf(inPrice2[(i == 0 ? 1 : 0)]) * 10) : 0;
            int qty3 = (inQty3[i] != ' ') ? Integer.parseInt(String.valueOf(inQty3[i])) : 0;
            int price3 = (inPrice3[i] != ' ') ? Integer.parseInt(String.valueOf(inPrice3[i])) * 100 + Integer.parseInt(String.valueOf(inPrice3[(i == 0 ? 1 : 0)]) * 10) : 0;

            if (qty > 0) {
                BigDecimal lineAmount = new BigDecimal(qty).multiply(new BigDecimal("100.0"))
                        .divide(new BigDecimal("100.0"), RoundingMode.HALF_UP)
                        .add(new BigDecimal(qty2).multiply(new BigDecimal("100.0")).divide(new BigDecimal("100.0"), RoundingMode.HALF_UP)
                        .add(new BigDecimal(qty3).multiply(new BigDecimal("100.0")).divide(new BigDecimal("100.0"), RoundingMode.HALF_UP)));
                gross = gross.add(lineAmount);
                System.out.print("LINE " + (i + 1) + " ");
                System.out.print(qty + " X ");
                System.out.print(price / 100.0 + "." + (price % 100 < 10 ? "0" + (price % 100) : price % 100) + " = ");
                System.out.print(lineAmount.setScale(2, RoundingMode.HALF_UP) + "\n");
            }
        }

        if (inClass == 'T') {
            discountPct = new BigDecimal("0.15");
        } else if (inClass == 'S') {
            discountPct = new BigDecimal("0.25");
        }

        discount = gross.multiply(discountPct);
        BigDecimal grossMinusDiscount = gross.subtract(discount);
        tax = grossMinusDiscount.multiply(new BigDecimal("0.0825"));
        due = grossMinusDiscount.add(tax).subtract(new BigDecimal(inCredit));

        System.out.print("GROSS     ");
        System.out.print(gross.setScale(2, RoundingMode.HALF_UP));
        System.out.print(" ");
        System.out.print(discount.setScale(2, RoundingMode.HALF_UP));
        System.out.print(" ");
        System.out.print(tax.setScale(2, RoundingMode.HALF_UP));
        System.out.print(" ");
        System.out.print(inCredit == ' ') ? " " : "CR";
        System.out.print(" ");
        System.out.print(due.setScale(2, RoundingMode.HALF_UP));
        System.out.print(" ");
        System.out.print(due.setScale(2, RoundingMode.HALF_UP) < 0 ? due.toString().substring(0, 1) : " ");
        System.out.print(due.toString().substring(1));
        System.out.print(" CR");
        System.out.println();

        System.out.println();
    }
}
