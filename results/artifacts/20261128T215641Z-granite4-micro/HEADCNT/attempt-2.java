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

        // Initialize department data
        String[] deptNames = {"ENG", "OPS", "FIN", "HR"};
        String[] deptCodes = {"ENG", "OPS", "FIN", "HR"};
        int[] deptCounts = {0, 0, 0, 0}; // [active, leave, avgRateSum, unknown, other]
        BigDecimal[] deptRateSums = {BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO};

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
                writeDeptSummary(writer, deptNames[i], deptCodes[i], deptCounts[i], deptRateSums[i]);
            }

            // Write unknown department summary
            writeDeptSummary(writer, "UNKNOWN", "UNKNOWN", deptCounts[3], BigDecimal.ZERO);

            // Write other status summary
            writeDeptSummary(writer, "OTHER", "OTHER", deptCounts[4], BigDecimal.ZERO);
        }
    }

    private static void processEmployee(String empId, String empName, String empDept, String empRate, String empHours, String empStatus) {
        // Convert rates and hours to BigDecimal
        BigDecimal rate = new BigDecimal(empRate);
        BigDecimal hours = new BigDecimal(empHours);

        // Initialize department index
        int deptIndex = -1;
        for (int i = 0; i < deptNames.length; i++) {
            if (deptNames[i].equals(empDept)) {
                deptIndex = i;
                break;
            }
        }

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

    private static void writeDeptSummary(BufferedWriter writer, String deptName, String deptCode, int deptCount, BigDecimal deptRateSum) throws IOException {
        if (deptCount == 0) {
            writer.write(deptName + " DEPT");
            writer.newLine();
            return;
        }

        BigDecimal avgRate = deptRateSum.divide(new BigDecimal(deptCount), 20, RoundingMode.HALF_UP);
        String deptNote = deptCount == 0 ? "NO STAFF" : "";

        writer.write(deptCode + " " + deptCount + " " + deptCount + " " + avgRate.setScale(2, RoundingMode.HALF_UP) + " " + deptNote);
        writer.newLine();
    }
}
