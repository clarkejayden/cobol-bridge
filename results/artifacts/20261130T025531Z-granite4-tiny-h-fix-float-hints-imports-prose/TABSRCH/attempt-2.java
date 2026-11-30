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
        String inCode = line.substring(0, 2);
        String state = inCode.substring(0, 2);
        String rate = "NOT FOUND [" + inCode + "]";

        for (int i = 0; i < 4; i++) {
            if (state.equals("NY") || state.equals("NJ") || state.equals("CA") || state.equals("TX")) {
                rate = state + inCode.substring(2);
                break;
            }
        }

        System.out.println("STATE " + state + " RATE " + rate);
    }
}
