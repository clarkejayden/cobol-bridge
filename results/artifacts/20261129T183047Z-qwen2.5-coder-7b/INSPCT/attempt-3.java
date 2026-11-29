import java.io.BufferedReader;
import java.io.InputStreamReader;

public class Main {
    public static void main(String[] args) throws Exception {
        String line = new BufferedReader(new InputStreamReader(System.in)).readLine();
        if (line == null) {
            line = "";
        }
        line = line + "                    ".substring(0, 20 - line.length());

        String inText = line.substring(0, 20);

        int wsCountA = 0;
        int wsLead = 0;
        String wsWork = inText;

        // Count leading spaces
        for (int i = 0; i < inText.length(); i++) {
            if (inText.charAt(i) == ' ') {
                wsLead++;
            } else {
                break;
            }
        }

        // Count 'A' characters
        for (char c : inText.toCharArray()) {
            if (c == 'A') {
                wsCountA++;
            }
        }

        // Replace 'A' with '*'
        wsWork = wsWork.replace('A', '*');

        // Convert 'BN' to 'XY'
        wsWork = wsWork.replace("BN", "XY");

        // Format the count of 'A' and leading spaces to match COBOL output
        String countAFormatted = String.format("%02d", wsCountA);
        String leadFormatted = String.format("%02d", wsLead);

        System.out.println("A COUNT " + countAFormatted);
        System.out.println("LEADING " + leadFormatted);
        System.out.println("RESULT  [" + wsWork + "]");
    }
}
