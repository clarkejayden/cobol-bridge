import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class Main {
    public static void main(String[] args) throws Exception {
        Path empFile = Path.of("EMPFILE");
        Path deptSumFile = Path.of("DEPTSUM");

        Map<String, Department> departmentCounts = new HashMap<>();
        departmentCounts.put("ENG", new Department("ENG", 0, 0, new BigDecimal("0.00")));
        departmentCounts.put("OPS", new Department("OPS", 0, 0, new BigDecimal("0.00")));
        departmentCounts.put("FIN", new Department("FIN", 0, 0, new BigDecimal("0.00")));
        departmentCounts.put("HR ", new Department("HR ", 0, 0, new BigDecimal("0.00")));

        try (BufferedReader empReader = Files.newBufferedReader(empFile);
             BufferedWriter deptSumWriter = Files.newBufferedWriter(deptSumFile)) {

            String line;
            while ((line = empReader.readLine()) != null) {
                String departmentCode = line.substring(20, 23);
                Department department = departmentCounts.get(departmentCode);
                if (department != null) {
                    String status = line.substring(32, 33);
                    switch (status) {
                        case "A":
                            department.activeCount++;
                            department.rateSum = department.rateSum.add(new BigDecimal(line.substring(23, 26)));
                            break;
                        case "L":
                            department.leaveCount++;
                            break;
                        default:
                            department.unknownCount++;
                            break;
                    }
                } else {
                    departmentCounts.get("UNKNOWN").unknownCount++;
                }
            }
        }

        try (BufferedWriter deptSumWriter = Files.newBufferedWriter(deptSumFile)) {
            for (int i = 1; i <= 4; i++) {
                Department department = departmentCounts.get("ENG".equals("ENG") ? "ENG" : "OPS".equals("OPS") ? "OPS" : "FIN".equals("FIN") ? "FIN" : "HR ".equals("HR ") ? "HR " : "UNKNOWN");
                String departmentCode = department.code;
                int activeCount = department.activeCount;
                int leaveCount = department.leaveCount;
                BigDecimal avgRate = department.rateSum.divide(new BigDecimal(department.activeCount), BigDecimal.ROUND_HALF_UP);

                deptSumWriter.write(departmentCode);
                deptSumWriter.write("  ");
                deptSumWriter.format("%3d", activeCount);
                deptSumWriter.write("  ");
                deptSumWriter.format("%3d", leaveCount);
                deptSumWriter.write("  ");
                deptSumWriter.format(avgRate.scale() == 0 ? "%d", avgRate.intValue() : avgRate.stripTrailingZeros().toPlainString());
                deptSumWriter.write("  ");
                deptSumWriter.write(department.activeCount == 0 ? "NO STAFF" : "");
                deptSumWriter.write("\n");
            }
        }

        if (departmentCounts.get("UNKNOWN").unknownCount > 0) {
            System.out.println("UNKNOWN DEPT " + departmentCounts.get("UNKNOWN").unknownCount);
        }
        if (departmentCounts.get("OTHER").unknownCount > 0) {
            System.out.println("OTHER STATUS " + departmentCounts.get("OTHER").unknownCount);
        }
    }

    private static class Department {
        String code;
        int activeCount;
        int leaveCount;
        BigDecimal rateSum;

        public Department(String code, int activeCount, int leaveCount, BigDecimal rateSum) {
            this.code = code;
            this.activeCount = activeCount;
            this.leaveCount = leaveCount;
            this.rateSum = rateSum;
        }
    }
}
