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
                wsDays = new BigDecimal((inRec[10 + i * 8] - '0') * 10 + (inRec[11 + i * 8] - '0'));
                switch ((inRec[2] - '0')) {
                    case 0:
                    case 1:
                    case 2:
                        wsCost = new BigDecimal(inRec[10 + i * 8 + 2] - '0');
                        break;
                    case 3:
                    case 4:
                    case 5:
                    case 6:
                    case 7:
                    case 8:
                    case 9:
                        wsCost = new BigDecimal(inRec[10 + i * 8 + 2] - '0');
                        wsCost = wsCost.add(new BigDecimal("0.4").multiply(new BigDecimal(inRec[2] - '0')));
                        break;
                    default:
                        wsCost = new BigDecimal(inRec[10 + i * 8 + 2] - '0');
                        wsCost = wsCost.add(new BigDecimal("0.65").multiply(new BigDecimal(inRec[2] - '0')));
                        break;
                }
                break;
            }
        }

        if (inExpress == 'Y') {
            wsCost = wsCost.multiply(new BigDecimal(2));
            if (wsDays.intValue() > 1) {
                wsDays = wsDays.subtract(new BigDecimal(1));
            }
        }

        StringBuilder wsLabel = new StringBuilder();
        wsLabel.append("TO ");
        wsLabel.append(inCity);
        wsLabel.append(" / ");
        wsLabel.append(inZone);
        wsLabel.append("  ");

        System.out.println("LABEL  [" + wsLabel + "]");
        System.out.println("COST   $" + wsCost.setScale(2, RoundingMode.HALF_UP));
        System.out.println("DAYS   " + wsDays.intValue());

        if (inRec[6] == ' ') {
            System.out.println("WARNING: DIGITS IN CITY");
        }
    }
}
