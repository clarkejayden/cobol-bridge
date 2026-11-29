public class Main {

    public static void main(String[] args) throws Exception {
        String line = new java.io.BufferedReader(
                new java.io.InputStreamReader(System.in)).readLine();

        // Pad the input line to the record length (19 characters)
        if (line == null || line.length() < 19) {
            line = line + "                     ";
        } else {
            line = line.substring(0, 19).trim();
        }

        // Slice fields by the offsets given
        String inZone = line.substring(0, 2);
        BigDecimal inWeight = new BigDecimal(line.substring(2, 6));
        String inCity = line.substring(6, 18);
        String inExpress = line.substring(18, 19);

        // Shipping zones
        String[] zoneData = {
                "Z1004501",
                "Z2007502",
                "Z3012003"
        };

        // Base costs and days for each zone
        BigDecimal[] baseCosts = new BigDecimal[3];
        int[] days = new int[3];

        for (int i = 0; i < 3; i++) {
            String zone = zoneData[i];
            baseCosts[i] = new BigDecimal(zone.substring(0, 2));
            days[i] = Integer.parseInt(zone.substring(2, 4));
        }

        // Determine the zone index
        int zoneIndex = 0;
        for (int i = 0; i < 3; i++) {
            if (inZone.equals(zoneData[i].substring(0, 2))) {
                zoneIndex = i;
                break;
            }
        }

        // Evaluate weight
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

        // Double cost if express
        if (inExpress.equals("Y")) {
            cost = cost.setScale(2, RoundingMode.HALF_UP);
            cost = cost.multiply(new BigDecimal("2"));
            if (cost.compareTo(BigDecimal.valueOf(1)) > 0) {
                cost = cost.subtract(BigDecimal.valueOf(1));
            }
        }

        // Build the label
        String label = "TO " + inCity + " / " + inZone;

        // Display results
        System.out.println("LABEL  [" + label + "]");
        System.out.println("COST   " + cost);
        System.out.println("DAYS   " + days[zoneIndex]);

        // Warning if digits are present in the city
        int digits = 0;
        for (char c : inCity.toCharArray()) {
            if (Character.isDigit(c)) {
                digits++;
            }
        }
        if (digits > 0) {
            System.out.println("WARNING: DIGITS IN CITY " + digits);
        }
    }
}
