import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();
        while (line.length() < 2) {
            line += " ";
        }
        String inCode = line.substring(0, 2).trim();
        scanner.close();

        BigDecimal outRate = BigDecimal.ZERO;
        boolean found = false;

        String[] tableData = {
            "NY0400",
            "NJ0663",
            "CA0725",
            "TX0625"
        };

        for (String entry : tableData) {
            String state = entry.substring(0, 2);
            BigDecimal rate = new BigDecimal(entry.substring(2)).setScale(4, RoundingMode.HALF_UP);
            if (state.equals(inCode)) {
                outRate = rate;
                found = true;
                break;
            }
        }

        if (found) {
            System.out.printf("STATE %-2s RATE %s%n", inCode, outRate);
        } else {
            System.out.printf("NOT FOUND [%s]%n", inCode);
        }
    }
}
