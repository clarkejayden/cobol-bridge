import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Main {

    public static void main(String[] args) throws Exception {
        // Input file
        Path empFile = Paths.get("EMPFILE");
        Files.createFile(empFile);

        // Output file
        Path deptSumFile = Paths.get("DEPTSUM");
        Files.createFile(deptSumFile);

        // Open input file
        try (BufferedReader reader = new BufferedReader(new FileReader(empFile))) {
            // Read each line into the input file
            String line;
            while ((line = reader.readLine()) != null) {
                // Pad line to the record length (33)
                line = String.format("%33s", line).trim();
                // Split line into fields
                String empId = line.substring(0, 5);
                String empName = line.substring(5, 20);
                String empDept = line.substring(20, 23);
                String empRate = line.substring(23, 28);
                String empHours = line.substring(28, 32);
                String empStatus = line.substring(32, 33);

                // Process employee record
                processEmployee(empId, empName, empDept, empRate, empHours, empStatus);
            }
        }

        // Open output file
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(deptSumFile))) {
            // Write department summaries
            for (int i = 0; i < 4; i++) {
                writeDeptSummary(writer, i);
            }

            // Write unknown department summary
            writeDeptSummary(writer, "UNKNOWN");

            // Write other status summary
            writeDeptSummary(writer, "OTHER");
        }
    }

    private static void processEmployee(String empId, String empName, String empDept, String empRate, String empHours, String empStatus) {
        // Convert rates and hours to BigDecimal
        BigDecimal rate = new BigDecimal(empRate);
        BigDecimal hours = new BigDecimal(empHours);

        // Department codes
        String[] deptNames = {"ENG", "OPS", "FIN", "HR"};
        String[] deptCodes = {"ENG", "OPS", "FIN", "HR"};

        // Index for department
        int deptIndex = -1;
        for (int i = 0; i < deptNames.length; i++) {
            if (deptNames[i].equals(empDept)) {
                deptIndex = i;
                break;
            }
        }

        // Initialize department counts
        static int[] deptCounts = {0, 0, 0, 0}; // [active, leave, avgRateSum, unknown, other]
        static BigDecimal[] deptRateSums = {BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO};

        // Update department counts and rate sums
        if (deptIndex >= 0) {
            switch (empStatus) {
                case "A":
                    deptCounts[deptIndex] += 1;
                    deptRateSums[deptIndex] = deptRateSums[deptIndex].add(rate);
                    break;
                case "L":
                    deptCounts[deptIndex] += 1;
                    deptRateSums[deptIndex] = deptRateSums[deptIndex].add(rate);
                    break;
                default:
                    deptCounts[3] += 1;
                    deptCounts[4] += 1;
            }
        } else {
            deptCounts[3] += 1;
        }
    }

    private static void writeDeptSummary(BufferedWriter writer, String status) throws IOException {
        // Write department summaries
        for (int i = 0; i < 4; i++) {
            if (deptCounts[i] == 0) {
                writer.write(status + " DEPT");
                writer.newLine();
                return;
            }
        }

        // Write summary for each department
        for (int i = 0; i < 4; i++) {
            BigDecimal avgRate = i < deptCounts[i] ? deptRateSums[i].divide(new BigDecimal(deptCounts[i]), 20, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            String deptCode = deptCodes[i];
            String deptNote = deptCounts[i] == 0 ? "NO STAFF" : "";

            writer.write(deptCode + " " + deptCounts[i] + " " + deptCounts[i] + " " + avgRate.setScale(2, RoundingMode.HALF_UP) + " " + deptNote);
            writer.newLine();
        }
    }
}
