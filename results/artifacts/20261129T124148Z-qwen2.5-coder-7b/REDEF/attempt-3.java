import java.io.BufferedReader;
import java.io.InputStreamReader;

public class Main {
    public static void main(String[] args) throws Exception {
        String line = new BufferedReader(new InputStreamReader(System.in)).readLine();
        if (line == null || line.trim().isEmpty()) {
            System.out.println("YEAR  0000");
            System.out.println("MONTH 00");
            System.out.println("DAY   00");
            System.out.println("CODE TEXT");
        } else {
            line = String.format("%-12s", line).replace(' ', '0');

            String inDate = line.substring(0, 8);
            String inCode = line.substring(8, 12);

            String yyyy = inDate.substring(0, 4);
            String mm = inDate.substring(4, 6);
            String dd = inDate.substring(6, 8);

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
}
