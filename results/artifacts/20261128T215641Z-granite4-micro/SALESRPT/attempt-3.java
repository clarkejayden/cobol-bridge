import java.io.*;
import java.math.BigDecimal;
import java.math.MathContext;
import java.nio.file.*;
import java.util.*;

public class Main {

    public static void main(String[] args) throws Exception {
        // Input parameters
        Scanner input = new Scanner(System.in);
        String parmMinStr = input.nextLine();
        BigDecimal parmMin = new BigDecimal(parmMinStr, new MathContext(2));

        // File handling
        Path salesFile = Path.of("SALESFILE");
        Path reportFile = Path.of("REPORT");

        // Working storage
        BigDecimal wsPrevRegion = BigDecimal.ZERO; // spaces
        BigDecimal wsRegionTotal = BigDecimal.ZERO;
        BigDecimal wsRegionCount = BigDecimal.ZERO;
        BigDecimal wsGrandTotal = BigDecimal.ZERO;
        BigDecimal wsBreaks = BigDecimal.ZERO;
        BigDecimal wsSkipped = BigDecimal.ZERO;

        // Read sales file
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(salesFile)))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] fields = line.split(" ", 17);
                BigDecimal saleRegion = new BigDecimal(fields[0].trim());
                BigDecimal saleAmount = new BigDecimal(fields[10].trim());

                // Process sale
                if (!saleRegion.equals(wsPrevRegion) && !wsPrevRegion.equals(BigDecimal.ZERO)) {
                    wsBreaks = wsBreaks.add(BigDecimal.ONE);
                    wsRegionTotal = wsRegionTotal.add(wsRegionCount);
                    wsGrandTotal = wsGrandTotal.add(wsRegionTotal);
                    wsRegionCount = BigDecimal.ZERO;
                }

                if (saleRegion.equals(wsPrevRegion) && saleAmount.compareTo(parmMin) >= 0) {
                    wsRegionCount = wsRegionCount.add(BigDecimal.ONE);
                    wsRegionTotal = wsRegionTotal.add(saleAmount);
                    wsGrandTotal = wsGrandTotal.add(saleAmount);
                } else {
                    wsSkipped = wsSkipped.add(BigDecimal.ONE);
                }

                wsPrevRegion = saleRegion;
            }
        }

        // Write report file
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(reportFile))) {
            // Region break lines
            for (String region : new String[]{"NORT", "SOUT", "EAST", "WEST"}) {
                BigDecimal count = wsRegionCount;
                BigDecimal total = wsRegionTotal;
                writer.write(String.format("%-6s %-4s %9s", "REGION", region, count));
                writer.write(String.format("%-9s %19.2f\n", "TOTAL", total));
                wsRegionTotal = BigDecimal.ZERO;
                wsRegionCount = BigDecimal.ZERO;
            }

            // Grand total line
            writer.write("TOTAL " + wsGrandTotal.setScale(2));
            writer.write("\n");

            // End-of-file line
            writer.write("REGIONS " + wsBreaks);
            writer.write("\nSKIPPED " + wsSkipped);
        }
    }
}
