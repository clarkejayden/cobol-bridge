import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();
        while (line.length() < 4) {
            line += " ";
        }
        scanner.close();

        int inAge = Integer.parseInt(line.substring(0, 3));
        char inMember = line.charAt(3);

        BigDecimal wsFee = BigDecimal.ZERO;
        String outFee = "";
        String groupCategory = "";

        if (inAge >= 0 && inAge <= 12) {
            if (inMember == 'Y') {
                wsFee = BigDecimal.ZERO;
                groupCategory = "GROUP CHILD";
            } else {
                wsFee = BigDecimal.valueOf(15);
                groupCategory = "GROUP ADULT";
            }
        } else if (inAge >= 13 && inAge <= 19) {
            if (inMember == 'Y') {
                wsFee = BigDecimal.valueOf(5);
                groupCategory = "GROUP TEEN";
            } else {
                wsFee = BigDecimal.valueOf(8);
                groupCategory = "GROUP ADULT";
            }
        } else if (inAge >= 65 && inAge <= 120) {
            wsFee = BigDecimal.valueOf(6);
            groupCategory = "GROUP SENIOR";
        } else {
            if (inMember == 'Y') {
                wsFee = BigDecimal.valueOf(10);
                groupCategory = "GROUP ADULT";
            } else {
                wsFee = BigDecimal.valueOf(15);
                groupCategory = "GROUP ADULT";
            }
        }

        outFee = wsFee.setScale(2, RoundingMode.HALF_UP).toString();
        System.out.println("FEE " + outFee);
        System.out.println(groupCategory);
    }
}
