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
        String inLine = line.substring(0, 30);
        String wsA = "        ";
        String wsB = "        ";
        String wsC = "        ";
        int wsN = 0;

        int pos = 0;
        while (pos < 30) {
            int commaPos = inLine.indexOf(',', pos);
            if (commaPos == -1) {
                commaPos = 30;
            }
            String field = inLine.substring(pos, commaPos).trim();
            if (field.length() > 8) {
                field = field.substring(0, 8);
            }
            wsA = wsA.concat(field);
            if (commaPos < 30) {
                field = inLine.substring(pos + 1, commaPos).trim();
                wsB = wsB.concat(field);
                field = inLine.substring(commaPos + 1, commaPos + 9).trim();
                wsC = wsC.concat(field);
                wsN++;
                pos = commaPos + 1;
            } else {
                field = inLine.substring(pos + 1, commaPos).trim();
                wsB = wsB.concat(field);
                field = inLine.substring(commaPos + 1, commaPos + 9).trim();
                wsC = wsC.concat(field);
                wsN++;
                pos = commaPos + 1;
            }
        }

        System.out.println("A [" + wsA + "]");
        System.out.println("B [" + wsB + "]");
        System.out.println("C [" + wsC + "]");
        System.out.println("FIELDS " + wsN);

        System.exit(0);
    }
}
