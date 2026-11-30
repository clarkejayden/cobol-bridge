import java.io.BufferedReader;
import java.io.IOException;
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
        String inFirst = line.substring(0, 10).trim();
        String inLast = line.substring(10, 22).trim();

        StringBuilder wsOut = new StringBuilder("                                        ");
        int wsPtr = 1;

        int commaPos = inLast.indexOf(',');
        if (commaPos != -1) {
            String lastName = inLast.substring(0, commaPos).trim();
            String firstName = inLast.substring(commaPos + 2).trim();
            wsOut.append(lastName).append(", ").append(firstName);
            wsPtr = commaPos + 3;
        } else {
            wsOut.append(inLast).append(", ").append(inFirst);
        }

        if (wsOut.length() > 20) {
            System.out.println("TRUNCATED");
        }

        System.out.println("NAME [" + wsOut.substring(0, 20) + "] NEXT " + wsPtr);
    }
}
