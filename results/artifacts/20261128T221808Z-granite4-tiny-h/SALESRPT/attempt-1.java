import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws Exception {
        Path parmFile = Path.of("PARM-REC");
        Path salesFile = Path.of("SALESFILE");
        Path reportFile = Path.of("REPORT");

        BigDecimal parmMin = new BigDecimal(new BufferedReader(
                new InputStreamReader(System.in)).readLine().trim().padToLength(7));

        try (BufferedReader salesReader = Files.newBufferedReader(salesFile);
             BufferedReader reportWriter = Files.newBufferedWriter(reportFile);
             BufferedWriter parmReader = Files.newBufferedWriter(parmFile)) {

            parmReader.write(parmMin.toPlainString());
            parmReader.newLine();

            salesReader.lines().forEach(line -> processSale(line, parmMin, salesReader, reportWriter));
        }
    }

    private static void processSale(String line, BigDecimal parmMin, BufferedReader salesReader, BufferedWriter reportWriter) throws IOException {
        String region = line.substring(0, 4).trim();
        String rep = line.substring(4, 10).trim();
        BigDecimal amount = new BigDecimal(line.substring(10, 17).trim().padToLength(7));

        if (!isValidRegion(region) || amount.compareTo(parmMin) < 0) {
            salesReader.lines().forEach(l -> processSale(l, parmMin, salesReader, reportWriter));
            return;
        }

        String prevRegion = Main.WS_PREV_REGION;
        Main.WS_PREV_REGION = region;

        if (!prevRegion.equals(" ")) {
            reportRegionBreak(reportWriter, prevRegion, Main.WS_REGION_COUNT, Main.WS_REGION_TOTAL);
            Main.WS_REGION_COUNT = 0;
            Main.WS_REGION_TOTAL = 0;
        }

        Main.WS_REGION_COUNT++;
        Main.WS_REGION_TOTAL = Main.WS_REGION_TOTAL.add(amount);
        Main.WS_GRAND_TOTAL = Main.WS_GRAND_TOTAL.add(amount);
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
        Main.WS_REGION_COUNT = 0;
        Main.WS_REGION_TOTAL = 0;
    }

    private static void reportSalesTotal(BufferedWriter reportWriter, int breaks, int skipped) throws IOException {
        reportWriter.write("TOTAL ");
        reportWriter.write("REGION ");
        reportWriter.write(breaks.toString());
        reportWriter.write(" ");
        reportWriter.write(skipped.toString());
        reportWriter.write(" ");
        reportWriter.write(Main.WS_GRAND_TOTAL.stripTrailingZeros().toPlainString());
        reportWriter.newLine();
    }

    private static void padToLength(String str, int length) {
        if (str.length() < length) {
            str = str + " ".repeat(length - str.length());
        }
        Main.WS_PREV_REGION = str.substring(0, 4);
        Main.WS_REGION_COUNT = 0;
        Main.WS_REGION_TOTAL = 0;
    }
}
