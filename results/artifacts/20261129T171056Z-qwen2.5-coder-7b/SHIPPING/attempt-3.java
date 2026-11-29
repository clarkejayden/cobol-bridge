import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();
        while (line.length() < 19) {
            line += " ";
        }

        String inZone = line.substring(0, 2);
        BigDecimal inWeight = new BigDecimal(line.substring(2, 6)).setScale(1, RoundingMode.HALF_UP);
        String inCity = line.substring(6, 18).trim();
        String inExpress = line.substring(18, 19);

        String[] zoneData = {
            "Z1004501",
            "Z2007502",
            "Z3012003"
        };

        BigDecimal wsCost = BigDecimal.ZERO;
        int wsDays = 0;
        String wsLabel = "TO ".repeat(3);
        int wsDigits = 0;

        if (inZone.equals("Z1") || inZone.equals("Z2") || inZone.equals("Z3")) {
            for (int i = 0; i < zoneData.length; i++) {
                if (zoneData[i].startsWith(inZone)) {
                    wsDays = Integer.parseInt(zoneData[i].substring(2, 4));
                    BigDecimal baseCost = new BigDecimal(zoneData[i].substring(4, 8));
                    if (inWeight.compareTo(new BigDecimal("2.1")) <= 0) {
                        wsCost = baseCost;
                    } else if (inWeight.compareTo(new BigDecimal("20.1")) <= 0) {
                        wsCost = baseCost.multiply(new BigDecimal("1.5")).add(inWeight.multiply(new BigDecimal("0.4")));
                    } else {
                        wsCost = baseCost.multiply(new BigDecimal("2")).add(inWeight.multiply(new BigDecimal("0.65")));
                    }
                    break;
                }
            }
        } else {
            System.out.println("UNKNOWN ZONE " + inZone);
            return;
        }

        if (inWeight.compareTo(new BigDecimal("70.1")) > 0) {
            System.out.println("REJECTED: OVER 70 KG");
            return;
        }

        if (inExpress.equals("Y")) {
            wsCost = wsCost.multiply(new BigDecimal("2"));
            if (wsDays > 1) {
                wsDays--;
            }
        }

        for (char c : inCity.toCharArray()) {
            if (Character.isDigit(c)) {
                wsDigits++;
            }
        }

        wsLabel = "TO " + inCity + " / " + inZone + " / " + wsDays;

        System.out.println("LABEL  [" + wsLabel + "]");
        System.out.println("COST   $" + wsCost.setScale(2, RoundingMode.HALF_UP));
        System.out.println("DAYS   " + wsDays);
        if (wsDigits > 0) {
            System.out.println("WARNING: DIGITS IN CITY " + wsDigits);
        }
    }
}
