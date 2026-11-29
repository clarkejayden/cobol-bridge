import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Main {
    public static void main(String[] args) throws Exception {
        String line = new BufferedReader(new InputStreamReader(System.in)).readLine();
        if (line == null || line.trim().isEmpty()) {
            line = "000000000000";
        } else {
            line = String.format("%-12s", line).replace(' ', '0');
        }

        String inDate = line.substring(0, 8);
        String inCode = line.substring(8, 12);

        int yyyy = Integer.parseInt(inDate.substring(0, 4));
        int mm = Integer.parseInt(inDate.substring(4, 6));
        int dd = Integer.parseInt(inDate.substring(6, 8));

        System.out.println("YEAR  " + yyyy);
        System.out.println("MONTH " + mm);
        System.out.println("DAY   " + dd);

        try {
            int codeNum = Integer.parseInt(inCode);
            System.out.println("CODE NUMBER " + codeNum);
        } catch (NumberFormatException e) {
            System.out.println("CODE TEXT   " + inCode);
        }
    }
}
