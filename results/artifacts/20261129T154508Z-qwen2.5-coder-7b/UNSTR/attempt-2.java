import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Main {
    public static void main(String[] args) throws Exception {
        String line = new BufferedReader(new InputStreamReader(System.in)).readLine();
        if (line == null) {
            line = "";
        }
        line = String.format("%-30s", line).substring(0, 30);

        String inLine = line;
        String wsA = "          ";
        String wsB = "          ";
        String wsC = "          ";
        int wsN = 0;

        String[] parts = inLine.split(",", -1);
        for (int i = 0; i < parts.length; i++) {
            if (i == 0) {
                wsA = parts[i].trim();
            } else if (i == 1) {
                wsB = parts[i].trim();
            } else if (i == 2) {
                wsC = parts[i].trim();
            }
            wsN++;
        }

        // Ensure that the remaining fields are empty if there are fewer than three parts
        if (parts.length < 3) {
            wsB = "          ";
            wsC = "          ";
        }

        System.out.println("A [" + wsA + "]");
        System.out.println("B [" + wsB + "]");
        System.out.println("C [" + wsC + "]");
        System.out.println("FIELDS " + wsN);
    }
}
