import java.io.*;
import java.math.BigDecimal;
import java.nio.file.*;

public class Main {
    public static void main(String[] args) throws Exception {
        Path empFile = Path.of("EMPFILE");
        Path sumFile = Path.of("DEPTSUM");

        try (BufferedReader reader = Files.newBufferedReader(empFile);
             BufferedWriter writer = Files.newBufferedWriter(sumFile)) {

            String line;
            BigDecimal[] deptCounts = new BigDecimal[4];
            BigDecimal[] deptRateSums = new BigDecimal[4];
            int unknownCount = 0;
            int otherCount = 0;

            while ((line = reader.readLine()) != null) {
                line = line.stripTrailing();
                if (line.length() < 33) {
                    line = String.format("%-33s", line);
                }

                String empDept = line.substring(20, 23);
                BigDecimal empRate = Pic.num(line.substring(23, 28), "9(3)V99");
                char empStatus = line.charAt(32);

                int deptIndex = -1;
                for (int i = 0; i < 4; i++) {
                    if (empDept.equals("ENG")) deptIndex = 0;
                    else if (empDept.equals("OPS")) deptIndex = 1;
                    else if (empDept.equals("FIN")) deptIndex = 2;
                    else if (empDept.equals("HR ")) deptIndex = 3;
                    if (deptIndex != -1) break;
                }

                if (deptIndex == -1) {
                    unknownCount++;
                } else {
                    deptCounts[deptIndex] = deptCounts[deptIndex].add(BigDecimal.ONE);
                    deptRateSums[deptIndex] = deptRateSums[deptIndex].add(empRate);
                }

                if (empStatus == 'L') {
                    deptCounts[deptIndex] = deptCounts[deptIndex].add(BigDecimal.ONE);
                } else if (empStatus != 'A') {
                    otherCount++;
                }
            }

            for (int i = 0; i < 4; i++) {
                BigDecimal avgRate = deptCounts[i].compareTo(BigDecimal.ZERO) == 0
                        ? BigDecimal.ZERO
                        : deptRateSums[i].divide(deptCounts[i], 2, BigDecimal.ROUND_HALF_UP);
                String deptCode = deptIndex == 0 ? "ENG" : deptIndex == 1 ? "OPS" : deptIndex == 2 ? "FIN" : "HR ";
                String activeCount = deptCounts[i].toString();
                String leaveCount = deptCounts[i].toString();
                String avgRateStr = avgRate.toString();
                String note = deptCounts[i].compareTo(BigDecimal.ZERO) == 0 ? "NO STAFF" : "";

                String sumLine = String.format("%-3s %-2s %-3s %-2s %-3s %-1s %-10s",
                        deptCode, activeCount, leaveCount, avgRateStr, note);
                writer.write(sumLine + "\n");
            }

            System.out.println("UNKNOWN DEPT " + unknownCount);
            System.out.println("OTHER STATUS " + otherCount);
        }
    }
}
