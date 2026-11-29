import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Main {
    public static void main(String[] args) throws Exception {
        String line = new BufferedReader(new InputStreamReader(System.in)).readLine();
        if (line == null) {
            line = "";
        }
        line = String.format("%-12s", line).replace(' ', '0');

        String inDate = line.substring(0, 8);
        String inCode = line.substring(8, 12);

        if (inDate.length() == 8) {
            try {
                int yyyy = Integer.parseInt(inDate.substring(0, 4));
                int mm = Integer.parseInt(inDate.substring(4, 6));
                int dd = Integer.parseInt(inDate.substring(6, 8));

                System.out.println("YEAR  " + yyyy);
                System.out.println("MONTH " + mm);
                System.out.println("DAY   " + dd);
            } catch (NumberFormatException e) {
                System.out.println("YEAR  ");
                System.out.println("MONTH ");
                System.out.println("DAY   ");
            }
        } else {
            System.out.println("YEAR  ");
            System.out.println("MONTH ");
            System.out.println("DAY   ");
        }

        if (inCode.length() == 4) {
            try {
                int codeNum = Integer.parseInt(inCode);
                System.out.println("CODE NUMBER " + codeNum);
            } catch (NumberFormatException e) {
                System.out.println("CODE TEXT   " + inCode);
            }
        } else {
            System.out.println("CODE TEXT   ");
        }
    }
}
