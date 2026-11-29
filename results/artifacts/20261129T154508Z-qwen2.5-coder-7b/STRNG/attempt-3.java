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
        int wsPtr = 1;

        try {
            StringBuilder sb = new StringBuilder();
            sb.append(inLast).append(", ").append(inFirst);
            wsOut = sb.toString().substring(0, Math.min(20, sb.length()));
            wsPtr = wsOut.length() + 1;
        } catch (Exception e) {
            System.out.println("TRUNCATED");
        }

        // Ensure wsOut is padded with spaces to 20 characters
        wsOut = wsOut.substring(0, 20);

        System.out.println("NAME [" + wsOut + "]");
        System.out.println("NEXT " + wsPtr);
    }
}
