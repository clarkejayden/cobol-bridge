import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Main {
    public static void main(String[] args) throws IOException {
        String line = new BufferedReader(new InputStreamReader(System.in)).readLine();
        line = line.concat("                                                  ");
        int len = line.length();
        String IN_FIRST = line.substring(0, 12).trim();
        String IN_LAST = line.substring(12, 27).trim();
        String IN_DEPT = line.substring(27, 37).trim();

        String WS_FULL = IN_LAST + ", " + IN_FIRST + " (" + IN_DEPT + ")";
        System.out.println("ENTRY    [" + WS_FULL + "]");
        System.out.println("LENGTH   " + WS_FULL.length());

        int WS_COUNT_A = 0;
        for (char c : WS_FULL.toCharArray()) {
            if (c == 'A') {
                WS_COUNT_A++;
            }
        }
        System.out.println("A COUNT  " + WS_COUNT_A);

        int WS_COUNT_LEAD = 0;
        for (int i = 0; i < IN_FIRST.length(); i++) {
            if (IN_FIRST.charAt(i) == ' ') {
                WS_COUNT_LEAD++;
            } else {
                break;
            }
        }
        System.out.println("LEADING  " + WS_COUNT_LEAD);

        String WS_INITIALS = "";
        if (IN_FIRST.length() > 0 && IN_LAST.length() > 0) {
            WS_INITIALS = IN_FIRST.substring(0, 1).toUpperCase() + "." + IN_LAST.substring(0, 1).toUpperCase() + ".";
        }
        System.out.println("INITIALS [" + WS_INITIALS + "]");

        String WS_USERID = IN_LAST.substring(0, Math.min(6, IN_LAST.length())) + "." + IN_FIRST.substring(0, Math.min(1, IN_FIRST.length())) + "0";
        WS_USERID = WS_USERID.replace(' ', 'X');
        WS_USERID = WS_USERID.toUpperCase().replace('A', 'a').replace('E', 'e').replace('I', 'i').replace('O', 'o').replace('U', 'u');

        System.out.println("USERID   " + WS_USERID);

        String WS_FITTED = WS_FULL;
        WS_FITTED = WS_FITTED.replace('A', 'a').replace('E', 'e').replace('I', 'i').replace('O', 'o').replace('U', 'u');
        System.out.println("STYLED   [" + WS_FITTED + "]");
    }
}
