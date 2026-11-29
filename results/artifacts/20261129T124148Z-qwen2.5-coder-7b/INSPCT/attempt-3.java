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

        for (char c : inText.toCharArray()) {
            if (c == 'A') {
                wsCountA++;
            }
            if (c == ' ') {
                wsLead++;
            }
        }

        wsWork = wsWork.replace('A', '*');
        wsWork = wsWork.replace("BN", "XY");

        System.out.println("A COUNT " + String.format("%2d", wsCountA));
        System.out.println("LEADING " + String.format("%2d", wsLead));
        System.out.println("RESULT  [" + wsWork + "]");
    }
}
