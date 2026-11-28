import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Main {

    public static void main(String[] args) throws Exception {
        Path empFile = Path.of("EMPFILE");
        Path payFile = Path.of("PAYFILE");

        int recordsRead = 0;
        int paidEmployees = 0;
        int skippedEmployees = 0;
        BigDecimal totalGross = BigDecimal.ZERO;

        try (BufferedReader empReader = Files.newBufferedReader(empFile);
             BufferedWriter payWriter = Files.newBufferedWriter(payFile)) {

            String line;
            while ((line = empReader.readLine()) != null) {
                recordsRead++;
                String empId = line.substring(0, 5).trim();
                String empName = line.substring(5, 20).trim();
                String empDept = line.substring(20, 23).trim();
                String empRate = line.substring(23, 26).trim();
                String empHours = line.substring(28, 32).trim();
                String empStatus = line.substring(32, 33).trim();

                BigDecimal empRateBigDecimal = new BigDecimal(empRate);
                BigDecimal empHoursBigDecimal = new BigDecimal(empHours);

                BigDecimal grossPay = empHoursBigDecimal.multiply(empRateBigDecimal);
                if (empHoursBigDecimal.intValue() > 40) {
                    BigDecimal overtimeHours = empHoursBigDecimal.subtract(new BigDecimal("40"));
                    grossPay = grossPay.add(overtimeHours.multiply(empRateBigDecimal).multiply(new BigDecimal("1.5")));
                }

                String payFlag = "SPACES";
                if (!"A".equals(empStatus)) {
                    skippedEmployees++;
                } else {
                    if (empDept.equals("ENG") || empDept.equals("OPS") || empDept.equals("FIN") || empDept.equals("HR ")) {
                        paidEmployees++;
                        totalGross = totalGross.add(grossPay);
                        payFlag = "OVERTIME";
                    } else {
                        payFlag = "SPACES";
                    }
                }

                String payLine = String.format("%-5s%-15s%-3s%-3s%s%-9s%-9s",
                        empId, "", empDept, payFlag,
                        grossPay.setScale(2, RoundingMode.HALF_UP), "", empStatus);

                payWriter.write(payLine);
                payWriter.newLine();
            }
        }

        System.out.println("RECORDS READ " + recordsRead);
        System.out.println("PAID         " + paidEmployees);
        System.out.println("SKIPPED      " + skippedEmployees);
        System.out.println("TOTAL GROSS  " + totalGross.setScale(2, RoundingMode.HALF_UP));
    }
}
