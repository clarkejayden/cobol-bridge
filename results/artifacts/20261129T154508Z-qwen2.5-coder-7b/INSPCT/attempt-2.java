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

        for (int i = 0; i < inText.length(); i++) {
            char c = inText.charAt(i);
            if (c == 'A') {
                wsCountA++;
            }
            if (i == 0 && c == ' ') {
                wsLead++;
            }
        }

        wsWork = wsWork.replace('A', '*');
        wsWork = wsWork.replace("BN", "XY");

        System.out.println("A COUNT " + wsCountA);
        System.out.println("LEADING " + wsLead);
        System.out.println("RESULT  [" + wsWork + "]");
    }
}
