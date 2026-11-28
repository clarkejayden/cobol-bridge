import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Path parmFile = Path.of("PARM-REC");
        Path salesFile = Path.of("SALESFILE");
        Path reportFile = Path.of("REPORT");

        BigDecimal parmMin = new BigDecimal(new Scanner(System.in).nextLine().trim().padToLength(7));

        try (BufferedReader salesReader = Files.newBufferedReader(salesFile);
             BufferedWriter reportWriter = Files.newBufferedWriter(reportFile);
             BufferedWriter parmReader = Files.newBufferedWriter(parmFile)) {

            parmReader.write(parmMin.toPlainString());
            parmReader.newLine();

            String prevRegion = "";
            int regionCount = 0;
            BigDecimal regionTotal = BigDecimal.ZERO;
            BigDecimal grandTotal = BigDecimal.ZERO;

            salesReader.lines().forEach(line -> processSale(line, parmMin, salesReader, reportWriter, prevRegion, regionCount, regionTotal, grandTotal));
        }
    }

    private static void processSale(String line, BigDecimal parmMin, BufferedReader salesReader, BufferedWriter reportWriter, String prevRegion, int regionCount, BigDecimal regionTotal, BigDecimal grandTotal) throws IOException {
        String region = line.substring(0, 4).trim();
        String rep = line.substring(4, 10).trim();
        BigDecimal amount = new BigDecimal(line.substring(10, 17).trim().padToLength(7));

        if (!isValidRegion(region) || amount.compareTo(parmMin) < 0) {
            salesReader.lines().forEach(l -> processSale(l, parmMin, salesReader, reportWriter, prevRegion, regionCount, regionTotal, grandTotal));
            return;
        }

        String newRegion = region;
        if (!prevRegion.equals(" ")) {
            reportRegionBreak(reportWriter, prevRegion, regionCount, regionTotal);
            regionCount = 0;
            regionTotal = BigDecimal.ZERO;
        }

        regionCount++;
        regionTotal = regionTotal.add(amount);
        grandTotal = grandTotal.add(amount);

        prevRegion = newRegion;
    }

    private static boolean isValidRegion(String region) {
        return region.equals("NORT") || region.equals("SOUT") || region.equals("EAST") || region.equals("WEST");
    }

    private static void reportRegionBreak(BufferedWriter reportWriter, String region, int count, BigDecimal total) throws IOException {
        reportWriter.write("REGION ");
        reportWriter.write(region);
        reportWriter.write(" ");
        reportWriter.write(count.toString());
        reportWriter.write(" ");
        reportWriter.write(total.stripTrailingZeros().toPlainString());
        reportWriter.newLine();
        Main.resetFields();
    }

    private static void reportSalesTotal(BufferedWriter reportWriter, int breaks, int skipped) throws IOException {
        reportWriter.write("TOTAL ");
        reportWriter.write("REGION ");
        reportWriter.write(breaks.toString());
        reportWriter.write(" ");
        reportWriter.write(skipped.toString());
        reportWriter.write(" ");
        reportWriter.write(Main.formatGrandTotal());
        reportWriter.newLine();
    }

    private static void resetFields() {
        Main.WS_PREV_REGION = "";
        Main.WS_REGION_COUNT = 0;
        Main.WS_REGION_TOTAL = BigDecimal.ZERO;
        Main.WS_GRAND_TOTAL = BigDecimal.ZERO;
    }

    private static String formatGrandTotal() {
        BigDecimal grandTotal = Main.WS_GRAND_TOTAL.stripTrailingZeros();
        return grandTotal.scale() == 0 ? grandTotal.toPlainString() : grandTotal.toPlainString().replace(",", "");
    }
}
