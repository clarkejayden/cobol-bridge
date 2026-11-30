import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

public class Main {

    public static void main(String[] args) throws Exception {
        // Read one line from standard input, pad with spaces to ensure record length of 12
        String line = new java.io.BufferedReader(
                new java.io.InputStreamReader(System.in)).readLine();
        if (line == null) {
            line = " ".repeat(12);
        }

        // Define offsets and lengths for IN-REC
        String inDateStr = line.substring(0, 8);
        String inCodeStr = line.substring(8, 12);

        // Convert IN-DATE to BigDecimal with scale 0
        BigDecimal inDate = new BigDecimal(inDateStr).setScale(0, RoundingMode.HALF_UP);
        // Convert IN-CODE to BigDecimal with scale 0
        BigDecimal inCode = new BigDecimal(inCodeStr).setScale(0, RoundingMode.HALF_UP);

        // Extract year, month, day from WS-DATE
        int year = inDate.intValue();
        int month = (inDate % 10000).intValue() / 100;
        int day = inDate % 100;

        // Extract numeric code if possible
        BigDecimal numericCode = inCode;
        boolean isNumericCode = true;

        // Display results
        System.out.println("YEAR  " + year);
        System.out.println("MONTH " + month);
        System.out.println("DAY   " + day);
        if (numericCode.scale() == 0) {
            System.out.println("CODE NUMBER " + numericCode);
        } else {
            System.out.println("CODE TEXT   " + inCodeStr);
        }
    }
}
