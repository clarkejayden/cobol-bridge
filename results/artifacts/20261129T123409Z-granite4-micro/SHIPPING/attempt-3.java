import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();

        String inZone = line.substring(0, 2);
        BigDecimal inWeight = new BigDecimal(line.substring(2, 6));
        String inCity = line.substring(6, 18);
        String inExpress = line.substring(18, 19);

        String[] zoneData = {
                "Z1004501",
                "Z2007502",
                "Z3012003"
        };

        BigDecimal[] baseCosts = new BigDecimal[zoneData.length];
        int[] days = new int[zoneData.length];

        for (int i = 0; i < zoneData.length; i++) {
            String zone = zoneData[i];
            baseCosts[i] = new BigDecimal(zone.substring(0, 2));
            days[i] = Integer.parseInt(zone.substring(2, 4));
        }

        int zoneIndex = 0;
        for (int i = 0; i < zoneData.length; i++) {
            if (inZone.equals(zoneData[i].substring(0, 2))) {
                zoneIndex = i;
                break;
            }
        }

        BigDecimal cost;
        if (inWeight.compareTo(new BigDecimal("2.1")) <= 0) {
            cost = baseCosts[zoneIndex];
        } else if (inWeight.compareTo(new BigDecimal("20.1")) <= 0) {
            BigDecimal weightFactor = inWeight.subtract(new BigDecimal("20.1")).abs().setScale(2, RoundingMode.HALF_UP);
            BigDecimal baseCost = baseCosts[zoneIndex].setScale(2, RoundingMode.HALF_UP);
            BigDecimal weightPart = weightFactor.multiply(new BigDecimal("0.4")).setScale(2, RoundingMode.HALF_UP);
            cost = baseCost.add(weightPart);
        } else {
            BigDecimal weightFactor = inWeight.subtract(new BigDecimal("20.1")).abs().setScale(2, RoundingMode.HALF_UP);
            BigDecimal baseCost = baseCosts[zoneIndex].setScale(2, RoundingMode.HALF_UP);
            BigDecimal weightPart = weightFactor.multiply(new BigDecimal("0.65")).setScale(2, RoundingMode.HALF_UP);
            cost = baseCost.add(weightPart);
        }

        if (inExpress.equals("Y")) {
            cost = cost.setScale(2, RoundingMode.HALF_UP);
            cost = cost.multiply(new BigDecimal("2"));
            if (cost.compareTo(BigDecimal.valueOf(1)) > 0) {
                cost = cost.subtract(BigDecimal.valueOf(1));
            }
        }

        String label = "TO " + inCity + " / " + inZone;
        int digits = (int) inCity.chars().filter(ch -> Character.isDigit(ch)).count();

        System.out.println("LABEL  [" + label + "]");
        System.out.println("COST   " + cost);
        System.out.println("DAYS   " + days[zoneIndex]);

        if (digits > 0) {
            System.out.println("WARNING: DIGITS IN CITY " + digits);
        }
    }
}
