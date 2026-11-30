import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {
        // Read one line from standard input, pad with spaces to ensure record length of 4
        String line = new java.io.BufferedReader(
                new java.io.InputStreamReader(System.in)).readLine();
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
            wsFee = BigDecimal.ZERO;
        } else if (teen && member.equals("Y")) {
            wsFee = new BigDecimal("5");
        } else if (teen && any) {
            wsFee = new BigDecimal("8");
        } else if (senior && any) {
            wsFee = new BigDecimal("6");
        } else if (any && member.equals("Y")) {
            wsFee = new BigDecimal("10");
        } else {
            wsFee = new BigDecimal("15");
        }

        // Ensure OUT-FEE is formatted with 3 characters (padded with spaces if necessary)
        String formattedFee = wsFee.setScale(3, RoundingMode.HALF_UP).toPlainString().rightAdjusted(3);
        System.out.println("FEE " + formattedFee);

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
