import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        // Read input parameters
        String line = new java.io.BufferedReader(
            new java.io.InputStreamReader(System.in)).readLine();
        BigDecimal parmMin = new BigDecimal(line.trim());

        // Initialize working storage
        BigDecimal wsRegionTotal = BigDecimal.ZERO;
        int wsRegionCount = 0;
        BigDecimal wsGrandTotal = BigDecimal.ZERO;
        int wsBreaks = 0;
        int wsSkipped = 0;
        String wsPrevRegion = "";
        String wsLabel = "";
        String wsRegion = "";
        int wsCount = 0;
        BigDecimal wsAmount = BigDecimal.ZERO;

        // Open input and output files
        Path salesFilePath = Paths.get("SALESFILE");
        Path rptFilePath = Paths.get("REPORT");
        List<String> salesLines = Files.readAllLines(salesFilePath);
        List<String> rptLines = new ArrayList<>();

        // Process each sale record
        for (String saleLine : salesLines) {
            // Pad line to record length
            saleLine = String.format("%-17s", saleLine);

            // Extract fields
            String saleRegion = saleLine.substring(0, 4).trim();
            String saleRep = saleLine.substring(4, 10).trim();
            BigDecimal saleAmount = new BigDecimal(saleLine.substring(10, 17).trim());

            // Check if region is valid and sale amount is above minimum
            if (isValidRegion(saleRegion) && saleAmount.compareTo(parmMin) >= 0) {
                // Handle region change
                if (!saleRegion.equals(wsPrevRegion)) {
                    if (!wsPrevRegion.isEmpty()) {
                        writeRegionBreak(wsPrevRegion, wsRegionCount, wsRegionTotal, rptLines);
                    }
                    wsPrevRegion = saleRegion;
                }

                // Update region totals
                wsRegionCount++;
                wsRegionTotal = wsRegionTotal.add(saleAmount);
                wsGrandTotal = wsGrandTotal.add(saleAmount);
            } else {
                wsSkipped++;
            }
        }

        // Handle last region break
        if (!wsPrevRegion.isEmpty()) {
            writeRegionBreak(wsPrevRegion, wsRegionCount, wsRegionTotal, rptLines);
        }

        // Write grand total
        wsLabel = "TOTAL ";
        wsRegion = "";
        wsCount = 0;
        wsAmount = wsGrandTotal;
        writeReportLine(wsLabel, wsRegion, wsCount, wsAmount, rptLines);

        // Close files
        Files.write(rptFilePath, rptLines);

        // Output results
        System.out.println("REGIONS " + wsBreaks);
        System.out.println("SKIPPED " + wsSkipped);
    }

    private static boolean isValidRegion(String region) {
        return region.equals("NORT") || region.equals("SOUT") || region.equals("EAST") || region.equals("WEST");
    }

    private static void writeRegionBreak(String region, int count, BigDecimal amount, List<String> rptLines) {
        String label = "REGION";
        writeReportLine(label, region, count, amount, rptLines);
        wsBreaks++;
    }

    private static void writeReportLine(String label, String region, int count, BigDecimal amount, List<String> rptLines) {
        String line = String.format("%-6s %-4s %3d %12s\n", label, region, count, amount);
        rptLines.add(line);
    }
}
