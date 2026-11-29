import java.io.BufferedReader;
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
        line = line.concat("                                        ").substring(0, 12);

        char[] inDate = new char[8];
        char[] inCode = new char[4];
        System.arraycopy(line.toCharArray(), 0, inDate, 0, 8);
        System.arraycopy(line.toCharArray(), 8, inCode, 0, 4);

        int year = Integer.parseInt(new String(inDate));
        int month = Integer.parseInt(new String(inDate, 2, 2));
        int day = Integer.parseInt(new String(inDate, 4, 2));

        int codeNum = 0;
        String codeText = new String(inCode);
        try {
            codeNum = Integer.parseInt(new String(inCode));
        } catch (NumberFormatException e) {
            // Do nothing, codeNum remains 0
        }

        System.out.print("YEAR  " + String.format("%04d", year) + "\n");
        System.out.print("MONTH " + String.format("%02d", month) + "\n");
        System.out.print("DAY   " + String.format("%02d", day) + "\n");

        if (codeNum >= 0 && codeNum <= 9999) {
            System.out.println("CODE NUMBER " + String.format("%04d", codeNum));
        } else {
            System.out.println("CODE TEXT   " + codeText);
        }
    }
}
