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
        String inName = line.substring(0, 10).trim();
        String inNum = line.substring(10, 16).trim();

        String wsShort = inName;
        String wsLong = inName;
        String wsRight = inName;
        String wsSmall = inNum;

        BigDecimal bigNum = new BigDecimal(inNum);
        if (bigNum.scale() > 2) {
            bigNum = bigNum.setScale(2, RoundingMode.HALF_UP);
        }
        wsSmall = String.format("%03d.%02d", bigNum.intValue(), bigNum.intValue() < 0 ? 0 : bigNum.remainder(new BigDecimal("100")).intValue());

        System.out.println("SHORT [" + wsShort + "]");
        System.out.println("LONG  [" + wsLong + "]");
        System.out.println("RIGHT [" + wsRight + "]");
        System.out.println("SMALL " + wsSmall);

        System.exit(0);
    }
}
