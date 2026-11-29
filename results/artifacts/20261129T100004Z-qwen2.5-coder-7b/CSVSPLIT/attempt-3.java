import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();
        if (line == null || line.isEmpty()) {
            line = "                    ";
        }
        line = line + "                    ".substring(0, 40 - line.length());

        String inLine = line.substring(0, 40);
        String[] wsFields = new String[4];
        int[] wsLengths = new int[4];
        int wsFilled = 0;
        int wsCommas = 0;
        int wsPtr = 1;
        int wsI = 0;

        // Initialize fields and lengths
        for (int i = 0; i < 4; i++) {
            wsFields[i] = "";
            wsLengths[i] = 0;
        }

        // Count commas
        for (int i = 0; i < inLine.length(); i++) {
            if (inLine.charAt(i) == ',') {
                wsCommas++;
            }
        }

        // Split the line into fields
        int start = 0;
        for (int i = 0; i <= wsCommas + 1; i++) {
            int end = inLine.indexOf(',', start);
            if (end == -1) {
                end = inLine.length();
            }
            wsFields[i] = inLine.substring(start, end).trim();
            wsLengths[i] = wsFields[i].length();
            wsFilled++;
            start = end + 1;
        }

        // Handle header row
        if (wsCommas == 3) {
            System.out.println("HEADER ROW SKIPPED");
            return;
        }

        // Handle extra data after field 4
        if (wsFilled > 4) {
            System.out.println("EXTRA DATA AFTER FIELD 4");
        }

        // Display results
        System.out.println("COMMAS " + wsCommas + " FIELDS " + wsFilled);
        for (int i = 0; i < 4; i++) {
            System.out.println("FIELD " + (i + 1) + " LEN " + wsLengths[i] + " [" + wsFields[i] + "]");
        }
    }
}
