import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

public class Main {
    public static void main(String[] args) throws IOException, Exception {
        Path parmFile = Path.of("PARM-REC");
        Path salesFile = Path.of("SALESFILE");
        Path reportFile = Path.of("REPORT");

        String minStr = new BufferedReader(new BufferedReader(new InputStreamReader(System.in))).readLine();
        BigDecimal parmMin = minStr.isEmpty() ? BigDecimal.ZERO : new BigDecimal(minStr);

        Files.lines(salesFile).forEach(line -> {
            String region = line.substring(0, 4);
            String rep = line.substring(4, 10);
            BigDecimal amount = new BigDecimal(line.substring(10, 18));

            if (!isValidRegion(region) || amount.compareTo(parmMin) < 0) {
                synchronized (Main.class) {
                    Main.WS_SKIPPED++;
                }
            } else {
                synchronized (Main.class) {
                    if (!region.equals(Main.WS_PREV_REGION)) {
                        if (!Main.WS_PREV_REGION.equals(" ")) {
                            Main.regionBreak();
                        }
                        Main.WS_PREV_REGION = region;
                    }
                    Main.WS_REGION_COUNT++;
                    Main.WS_REGION_TOTAL = Main.WS_REGION_TOTAL.add(amount);
                    Main.WS_GRAND_TOTAL = Main.WS_GRAND_TOTAL.add(amount);
                }
            }
        });

        if (!Main.WS_PREV_REGION.equals(" ")) {
            Main.regionBreak();
        }

        System.out.printf("REGIONS %d%n", Main.WS_BRAKES);
        System.out.printf("SKIPPED %d%n", Main.WS_SKIPPED);
    }

    private static void regionBreak() {
        synchronized (Main.class) {
            Main.WS_BRAKES++;
            System.out.printf("REGION %s%n", Main.WS_PREV_REGION);
            System.out.printf("COUNT %d%n", Main.WS_REGION_COUNT);
            System.out.printf("TOTAL %s%n", Main.formatAmount(Main.WS_REGION_TOTAL));
            Main.WS_REGION_COUNT = 0;
            Main.WS_REGION_TOTAL = BigDecimal.ZERO;
        }
    }

    private static boolean isValidRegion(String region) {
        return Objects.equals(region, "NORT") || Objects.equals(region, "SOUT") ||
               Objects.equals(region, "EAST") || Objects.equals(region, "WEST");
    }

    private static String formatAmount(BigDecimal amount) {
        return String.format("%s", amount.stripTrailingZeros().toPlainString());
    }
}
