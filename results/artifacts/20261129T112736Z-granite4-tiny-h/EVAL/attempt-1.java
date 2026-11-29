import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Main {
    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String line = reader.readLine();
        if (line == null || line.isEmpty()) {
            line = "";
        }
        line = line.concat("                                        ");
        char inMember = line.charAt(3);
        int inAge = Integer.parseInt(line.substring(0, 3));
        BigDecimal fee = BigDecimal.ZERO;
        if (inAge <= 12) {
            fee = BigDecimal.ZERO;
        } else if (inAge >= 13 && inAge <= 19 && inMember == 'Y') {
            fee = BigDecimal.valueOf(5);
        } else if (inAge >= 13 && inAge <= 19) {
            fee = BigDecimal.valueOf(8);
        } else if (inAge >= 65) {
            fee = BigDecimal.valueOf(6);
        } else if (inMember == 'Y') {
            fee = BigDecimal.valueOf(10);
        } else {
            fee = BigDecimal.valueOf(15);
        }
        String outFee = String.format("%03d", fee.setScale(0, RoundingMode.DOWN));
        System.out.print("FEE " + outFee + "\n");
        if (inAge <= 12) {
            System.out.println("GROUP CHILD");
        } else if (inAge >= 13 && inAge <= 19 && inMember == 'Y') {
            System.out.println("GROUP TEEN");
        } else if (inAge >= 13 && inAge <= 19) {
            System.out.println("GROUP TEEN");
        } else if (inAge >= 65) {
            System.out.println("GROUP SENIOR");
        } else {
            System.out.println("GROUP ADULT");
        }
        System.exit(0);
    }
}
