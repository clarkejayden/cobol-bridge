import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        Path empFilePath = Paths.get("EMPFILE");
        Path payFilePath = Paths.get("PAYFILE");

        List<String> empLines = new ArrayList<>();
        List<String> payLines = new ArrayList<>();

        int wsRead = 0;
        int wsPaid = 0;
        int wsSkipped = 0;
        BigDecimal wsTotal = BigDecimal.ZERO;

        if (Files.exists(empFilePath)) {
            empLines = Files.readAllLines(empFilePath);
        }

        for (String empLine : empLines) {
            wsRead++;
            if (empLine.length() < 33) {
                empLine = String.format("%-33s", empLine);
            }

            String empId = empLine.substring(0, 5).trim();
            String empName = empLine.substring(5, 20).trim();
            String empDept = empLine.substring(20, 23).trim();
            BigDecimal empRate = Pic.num(empLine.substring(23, 28), "9(3)V99");
            BigDecimal empHours = Pic.num(empLine.substring(28, 32), "9(3)V9");
            char empStatus = empLine.charAt(32);

            if (empStatus == 'A' && "ENG OPS FIN HR ".contains(empDept)) {
                BigDecimal wsOtHours = empHours.subtract(new BigDecimal("40")).max(BigDecimal.ZERO);
                BigDecimal wsGross = empRate.multiply(new BigDecimal("40")).add(empRate.multiply(new BigDecimal("1.5")).multiply(wsOtHours));
                wsGross = wsGross.setScale(2, RoundingMode.HALF_UP);
                wsTotal = wsTotal.add(wsGross);

                wsPaid++;
                String plFlag = wsOtHours.compareTo(BigDecimal.ZERO) > 0 ? "OVERTIME" : "     ";
                String payLine = String.format("%-5s %-15s %-3s %-9s %-9s %-9s\n", empId, empName, empDept, Pic.show(wsGross, "Z,ZZZ,ZZ9.99"), plFlag, "");
                payLines.add(payLine);
            } else {
                wsSkipped++;
            }
        }

        if (!payLines.isEmpty()) {
            Files.write(payFilePath, payLines);
        }

        System.out.println("RECORDS READ " + wsRead);
        System.out.println("PAID         " + wsPaid);
        System.out.println("SKIPPED      " + wsSkipped);
        System.out.println("TOTAL GROSS  " + Pic.show(wsTotal, "ZZZ,ZZZ,ZZ9.99"));
    }
}
