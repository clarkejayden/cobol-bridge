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

        List<String> empLines = Files.readAllLines(empFilePath);
        List<String> payLines = new ArrayList<>();

        int wsRead = 0;
        int wsPaid = 0;
        int wsSkipped = 0;
        BigDecimal wsTotal = BigDecimal.ZERO;

        for (String empLine : empLines) {
            wsRead++;
            EmployeeRecord empRecord = parseEmployeeRecord(empLine);
            if (!empRecord.isActive() || !empRecord.isKnownDept()) {
                wsSkipped++;
            } else {
                wsPaid++;
                BigDecimal grossPay = calculateGrossPay(empRecord);
                wsTotal = wsTotal.add(grossPay);
                writePayRecord(payLines, empRecord, grossPay);
            }
        }

        Files.write(payFilePath, payLines);
        display("RECORDS READ", wsRead);
        display("PAID         ", wsPaid);
        display("SKIPPED      ", wsSkipped);
        display("TOTAL GROSS  ", wsTotal.setScale(2, RoundingMode.HALF_UP));
    }

    private static EmployeeRecord parseEmployeeRecord(String line) {
        String empId = line.substring(0, 5).trim();
        String empName = line.substring(5, 20).trim();
        String empDept = line.substring(20, 23).trim();
        BigDecimal empRate = new BigDecimal(line.substring(23, 28).trim());
        BigDecimal empHours = new BigDecimal(line.substring(28, 32).trim());
        char empStatus = line.charAt(32);

        return new EmployeeRecord(empId, empName, empDept, empRate, empHours, empStatus);
    }

    private static BigDecimal calculateGrossPay(EmployeeRecord empRecord) {
        BigDecimal grossPay;
        if (empRecord.getHours().compareTo(new BigDecimal("40")) > 0) {
            BigDecimal otHours = empRecord.getHours().subtract(new BigDecimal("40"));
            grossPay = empRecord.getRate().multiply(new BigDecimal("40")).add(empRecord.getRate().multiply(new BigDecimal("1.5")).multiply(otHours));
        } else {
            grossPay = empRecord.getRate().multiply(empRecord.getHours());
        }
        return grossPay.setScale(2, RoundingMode.HALF_UP);
    }

    private static void writePayRecord(List<String> payLines, EmployeeRecord empRecord, BigDecimal grossPay) {
        String payLine = String.format("%-5s%-15s%-3s%10.2f%-9s",
                empRecord.getId(), empRecord.getName(), empRecord.getDept(), grossPay, "OVERTIME");
        payLines.add(payLine);
    }

    private static void display(String label, Object value) {
        String formattedValue = formatValue(value);
        System.out.println(label + formattedValue);
    }

    private static String formatValue(Object value) {
        if (value instanceof Number) {
            BigDecimal number = new BigDecimal(value.toString());
            if (number.scale() == 0) {
                return String.format("%-10d", number.intValue());
            } else {
                return String.format("%-10.2f", number);
            }
        } else if (value instanceof String) {
            return String.format("%-10s", value);
        } else {
            return String.format("%-10s", value.toString());
        }
    }

    private static class EmployeeRecord {
        private String id;
        private String name;
        private String dept;
        private BigDecimal rate;
        private BigDecimal hours;
        private char status;

        public EmployeeRecord(String id, String name, String dept, BigDecimal rate, BigDecimal hours, char status) {
            this.id = id;
            this.name = name;
            this.dept = dept;
            this.rate = rate;
            this.hours = hours;
            this.status = status;
        }

        public String getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getDept() {
            return dept;
        }

        public BigDecimal getRate() {
            return rate;
        }

        public BigDecimal getHours() {
            return hours;
        }

        public boolean isActive() {
            return status == 'A';
        }

        public boolean isKnownDept() {
            return "ENG".equals(dept) || "OPS".equals(dept) || "FIN".equals(dept) || "HR ".equals(dept);
        }
    }
}
