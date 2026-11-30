import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.io.InputStreamReader;

public class Main {
    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String line = reader.readLine();
        if (line == null || line.isEmpty()) {
            line = "";
        }
        line = line.concat("                                        ");
        char[] inRec = line.toCharArray();

        char inZone = inRec[0];
        char inWeight = inRec[2];
        char inCity = inRec[6];
        char inExpress = inRec[18];

        boolean knownZone = false;
        for (int i = 0; i < 3; i++) {
            if (inZone == 'Z' && inRec[1] == (char) ('0' + i)) {
                knownZone = true;
                break;
            }
        }

        if (!knownZone) {
            System.out.println("UNKNOWN ZONE " + inZone);
            return;
        }

        BigDecimal wsCost = BigDecimal.ZERO;
        BigDecimal wsDays = BigDecimal.ZERO;
        for (int i = 0; i < 3; i++) {
            if (inZone == 'Z' && inRec[1] == (char) ('0' + i)) {
                int zoneBase = (inRec[10 + i * 8] - '0') * 10 + (inRec[11 + i * 8] - '0');
                int zoneDays = (inRec[12 + i * 8] - '0') * 10 + (inRec[13 + i * 8] - '0');
                BigDecimal baseRate = BigDecimal.valueOf(zoneBase);
                BigDecimal weightRate = BigDecimal.valueOf(inWeight - '0');
                if (inWeight <= '2') {
                    wsCost = baseRate;
                } else if (inWeight <= '20') {
                    wsCost = baseRate.multiply(BigDecimal.valueOf(1.5)).add(weightRate.multiply(BigDecimal.valueOf(0.4)));
                } else {
                    wsCost = baseRate.multiply(BigDecimal.valueOf(2)).add(weightRate.multiply(BigDecimal.valueOf(0.65)));
                }
                wsDays = BigDecimal.valueOf(zoneDays);
                break;
            }
        }

        if (inExpress == 'Y') {
            wsCost = wsCost.multiply(BigDecimal.valueOf(2));
            if (wsDays.intValue() > 1) {
                wsDays = wsDays.subtract(BigDecimal.valueOf(1));
            }
        }

        StringBuilder wsLabel = new StringBuilder();
        wsLabel.append("TO ");
        wsLabel.append(inCity);
        wsLabel.append(" / ");
        wsLabel.append(inZone);
        wsLabel.append("  ");

        System.out.println("LABEL  [" + wsLabel + "]");
        System.out.println("COST   $" + String.format("%.2f", wsCost));
        System.out.println("DAYS   " + wsDays.intValue());

        if (inRec[6] == ' ') {
            System.out.println("WARNING: DIGITS IN CITY");
        }
    }
}
