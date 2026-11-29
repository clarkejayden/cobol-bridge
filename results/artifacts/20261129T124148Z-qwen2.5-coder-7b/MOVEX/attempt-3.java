import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();
        while (line.length() < 16) {
            line += " ";
        }
        scanner.close();

        String inName = line.substring(0, 10).trim();
        String inNum = line.substring(10, 16).trim();

        String wsShort = inName.length() >= 4 ? inName.substring(0, 4) : "    ";
        String wsLong = inName.length() >= 14 ? inName.substring(0, 14) : "                ";
        String wsRight = String.format("%12s", inName.length() >= 12 ? inName.substring(0, 12) : "").trim();
        BigDecimal wsSmall = new BigDecimal(inNum).setScale(0, RoundingMode.DOWN);

        System.out.println("SHORT [" + wsShort + "]");
        System.out.println("LONG  [" + wsLong + "]");
        System.out.println("RIGHT [" + wsRight + "]");
        System.out.println("SMALL " + wsSmall);
    }
}
