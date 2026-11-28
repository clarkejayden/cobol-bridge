import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        // Read input parameter
        String line = new java.io.BufferedReader(
            new java.io.InputStreamReader(System.in)).readLine();
        BigDecimal parmMin = Pic.num(line, "9(5)V99");

        // Open input and output files
        Path salesFile = Paths.get("SALESFILE");
        Path rptFile = Paths.get("REPORT");
        List<String> salesLines = Files.readAllLines(salesFile);
        List<String> rptLines = Files.readAllLines(rptFile);

        // Initialize working storage
        BigDecimal wsRegionTotal = BigDecimal.ZERO;
        int wsRegionCount = 0;
        BigDecimal wsGrandTotal = BigDecimal.ZERO;
        int wsBreaks = 0;
        int wsSkipped = 0;
        String wsPrevRegion = "    ";
        String rlLabel = "REGION";
        String rlRegion = "    ";
        int rlCount = 0;
        BigDecimal rlAmount = BigDecimal.ZERO;

        // Process sales records
        for (String salesLine : salesLines) {
            String saleRegion = salesLine.substring(0, 4);
            String saleRep = salesLine.substring(4, 10);
            BigDecimal saleAmount = Pic.num(salesLine.substring(10, 18), "9(6)V99");

            if (!Pic.overflows(saleAmount, "9(5)V99", true)) {
                if (!saleRegion.equals(wsPrevRegion)) {
                    if (!wsPrevRegion.equals("    ")) {
                        writeRegionBreak(rptLines, wsPrevRegion, wsRegionCount, wsRegionTotal);
                    }
                    wsPrevRegion = saleRegion;
                }
                wsRegionCount++;
                wsRegionTotal = wsRegionTotal.add(saleAmount);
                wsGrandTotal = wsGrandTotal.add(saleAmount);
            } else {
                wsSkipped++;
            }
        }

        // Write final region break if necessary
        if (!wsPrevRegion.equals("    ")) {
            writeRegionBreak(rptLines, wsPrevRegion, wsRegionCount, wsRegionTotal);
        }

        // Write grand total
        rlLabel = "TOTAL ";
        rlRegion = "    ";
        rlCount = 0;
        rlAmount = wsGrandTotal;
        writeReportLine(rptLines, rlLabel, rlRegion, rlCount, rlAmount);

        // Write output
        System.out.println("REGIONS " + wsBreaks);
        System.out.println("SKIPPED " + wsSkipped);

        // Close files
        Files.write(rptFile, rptLines);
    }

    private static void writeRegionBreak(List<String> rptLines, String region, int count, BigDecimal amount) {
        String rlLabel = "REGION";
        String rlRegion = region;
        int rlCount = count;
        BigDecimal rlAmount = amount;
        writeReportLine(rptLines, rlLabel, rlRegion, rlCount, rlAmount);
        wsBreaks++;
    }

    private static void writeReportLine(List<String> rptLines, String label, String region, int count, BigDecimal amount) {
        String rlLabel = Pic.show(label, "X(6)");
        String rlRegion = Pic.show(region, "X(4)");
        String rlCount = Pic.show(count, "ZZZ9");
        String rlAmount = Pic.show(amount, "ZZZ,ZZZ,ZZ9.99");
        rptLines.add(rlLabel + rlRegion + " " + rlCount + " " + rlAmount);
    }
}
