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
        line = String.format("%-22s", line).substring(0, 22);

        String inFirst = line.substring(0, 10).trim();
        String inLast = line.substring(10, 22).trim();

        String wsOut = " ".repeat(20);
        int wsPtr = 0; // Initialize pointer to zero

        try {
            StringBuilder sb = new StringBuilder();
            sb.append(inLast).append(", ").append(inFirst);
            wsOut = sb.toString().substring(0, Math.min(20, sb.length()));
            wsPtr = wsOut.length(); // Update pointer to the length of wsOut
        } catch (Exception e) {
            System.out.println("TRUNCATED");
        }

        System.out.println("NAME [" + wsOut + "]");
        System.out.println("NEXT " + wsPtr);
    }
}
