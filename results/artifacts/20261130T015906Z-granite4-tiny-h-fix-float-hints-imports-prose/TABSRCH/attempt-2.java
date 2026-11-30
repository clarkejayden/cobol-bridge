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

        switch (state) {
            case "NY":
                rate = "0400";
                break;
            case "NJ":
                rate = "0663";
                break;
            case "CA":
                rate = "0725";
                break;
            case "TX":
                rate = "0625";
                break;
        }

        BigDecimal rateBigDecimal = new BigDecimal(rate);
        rateBigDecimal = rateBigDecimal.setScale(4, RoundingMode.HALF_UP);
        String formattedRate = rateBigDecimal.stripTrailingZeros().toPlainString();

        System.out.println("STATE " + state + " RATE " + formattedRate);
    }
}
