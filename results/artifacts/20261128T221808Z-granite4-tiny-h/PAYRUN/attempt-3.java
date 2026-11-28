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
                BigDecimal empRate = new BigDecimal(line.substring(23, 26));
                BigDecimal empHours = new BigDecimal(line.substring(28, 32));
                String empStatus = line.substring(32, 33).trim();

                if (!"A".equals(empStatus) || !KNOWN_DEPT.contains(empDept)) {
                    skippedEmployees++;
                } else {
                    BigDecimal gross;
                    if (empHours.doubleValue() > 40) {
                        BigDecimal otHours = empHours.subtract(BigDecimal.valueOf(40));
                        gross = empRate.multiply(BigDecimal.valueOf(40))
                                .add(empRate.multiply(BigDecimal.valueOf(1.5)).multiply(otHours));
                        String flag = "OVERTIME";
                        paidEmployees++;
                    } else {
                        gross = empRate.multiply(empHours);
                        String flag = "";
                    }
                    totalGross = totalGross.add(gross);
                    writePayLine(payWriter, empId, flag, empName, empDept, gross);
                }
            }
        }

        System.out.println("RECORDS READ " + recordsRead);
        System.out.println("PAID         " + paidEmployees);
        System.out.println("SKIPPED      " + skippedEmployees);
        System.out.println("TOTAL GROSS  " + totalGross);
    }

    private static final String[] KNOWN_DEPT = {"ENG", "OPS", "FIN", "HR "};

    private static void writePayLine(BufferedWriter payWriter, String empId,
                                      String flag, String empName, String empDept,
                                      BigDecimal gross) throws IOException {
        StringBuilder payLine = new StringBuilder();
        payLine.append(empId).append(" ").append(flag).append(" ")
                .append(empName).append(" ").append(empDept).append(" ")
                .append(gross.stripTrailingZeros().toPlainString()).append(" ")
                .append(flag).trim();
        payWriter.write(payLine.toString());
        payWriter.newLine();
    }
}
