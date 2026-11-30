import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class Main {

    public static void main(String[] args) throws Exception {
        // Read one line from standard input, pad with spaces to ensure record length of 4
        Scanner scanner = new Scanner(new BufferedReader(new InputStreamReader(System.in)));
        String line = scanner.nextLine();
        if (line == null) {
            line = "    ";
        }

        // Define offsets and lengths for IN-REC
        int ageOffset = 0;
        int ageLength = 3;
        int memberOffset = 3;
        int memberLength = 1;

        // Extract age and member from input line
        int age = Integer.parseInt(line.substring(ageOffset, ageOffset + ageLength));
        String member = line.substring(memberOffset, memberOffset + memberLength);

        // Define 88-level ranges
        boolean child = age >= 0 && age <= 12;
        boolean teen = age >= 13 && age <= 19;
        boolean senior = age >= 65 && age <= 120;
        boolean any = child || teen || senior;

        // Determine fee based on conditions
        BigDecimal wsFee = new BigDecimal("0");
        if (child && any) {
            wsFee = BigDecimal.ZERO.setScale(0, RoundingMode.HALF_UP);
        } else if (teen && member.equals("Y")) {
            wsFee = new BigDecimal("5").setScale(0, RoundingMode.HALF_UP);
        } else if (teen && any) {
            wsFee = new BigDecimal("8").setScale(0, RoundingMode.HALF_UP);
        } else if (senior && any) {
            wsFee = new BigDecimal("6").setScale(0, RoundingMode.HALF_UP);
        } else if (any && member.equals("Y")) {
            wsFee = new BigDecimal("10").setScale(0, RoundingMode.HALF_UP);
        } else {
            wsFee = new BigDecimal("15").setScale(0, RoundingMode.HALF_UP);
        }

        // Display fee
        System.out.println("FEE " + wsFee);

        // Determine group classification
        String group;
        if (child) {
            group = "GROUP CHILD";
        } else if (teen) {
            group = "GROUP TEEN";
        } else if (senior) {
            group = "GROUP SENIOR";
        } else {
            group = "GROUP ADULT";
        }
        System.out.println("GROUP " + group);

        // Exit normally
        System.exit(0);
    }
}
