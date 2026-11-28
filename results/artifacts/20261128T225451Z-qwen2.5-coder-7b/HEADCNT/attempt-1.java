import java.io.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        Path empFilePath = Path.of("EMPFILE");
        Path sumFilePath = Path.of("DEPTSUM");

        List<String> empLines = Files.readAllLines(empFilePath);
        List<String> sumLines = new ArrayList<>();

        int[] deptCounts = new int[4];
        BigDecimal[] rateSums = new BigDecimal[4];
        int unknownCount = 0;
        int otherCount = 0;

        for (String line : empLines) {
            String empId = line.substring(0, 5).trim();
            String empDept = line.substring(20, 23).trim();
            BigDecimal empRate = new BigDecimal(line.substring(23, 28).trim());
            char empStatus = line.charAt(32);

            int deptIndex = Arrays.asList("ENG", "OPS", "FIN", "HR ").indexOf(empDept);
            if (deptIndex != -1) {
                deptCounts[deptIndex]++;
                rateSums[deptIndex] = rateSums[deptIndex].add(empRate);
            } else {
                unknownCount++;
            }

            if (empStatus == 'A') {
                deptCounts[deptIndex]++; // Re-counting active employees
                rateSums[deptIndex] = rateSums[deptIndex].add(empRate);
            } else if (empStatus == 'L') {
                deptCounts[deptIndex]++;
            } else {
                otherCount++;
            }
        }

        for (int i = 0; i < 4; i++) {
            BigDecimal avgRate = deptCounts[i] == 0 ? BigDecimal.ZERO : rateSums[i].divide(new BigDecimal(deptCounts[i]), 2, BigDecimal.ROUND_HALF_UP);
            String avgRateStr = avgRate.stripTrailingZeros().toPlainString();
            String note = deptCounts[i] == 0 ? "NO STAFF" : "";
            String sumLine = String.format("%-3s%5d%5d%6s", deptCounts[i] == 0 ? " " : deptCounts[i], deptCounts[i] == 0 ? 0 : deptCounts[i], deptCounts[i] == 0 ? 0 : deptCounts[i], avgRateStr + " " + note);
            sumLines.add(sumLine);
        }

        Files.write(sumFilePath, sumLines);

        System.out.println("UNKNOWN DEPT " + unknownCount);
        System.out.println("OTHER STATUS " + otherCount);
    }
}
