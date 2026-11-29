import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        Path inFilePath = Paths.get("INFILE");
        List<String> lines = Files.readAllLines(inFilePath);

        int wsCount = 0;
        BigDecimal wsTotal = BigDecimal.ZERO;
        String wsLast = "    ";

        for (String line : lines) {
            line = line.trim();
            if (line.length() < 11) {
                line = String.format("%-11s", line);
            }

            String inId = line.substring(0, 4);
            BigDecimal inAmt = new BigDecimal(line.substring(4, 11)).setScale(2);

            wsCount++;
            wsTotal = wsTotal.add(inAmt);
            wsLast = inId;
        }

        String outCount = String.format("%05d", wsCount);
        String outTotal = formatTotal(wsTotal);

        System.out.println("RECORDS " + outCount);
        System.out.println("TOTAL   " + outTotal);
        System.out.println("LAST    [" + wsLast + "]");
    }

    private static String formatTotal(BigDecimal total) {
        if (total.compareTo(BigDecimal.ZERO) == 0) {
            return "  .00";
        }
        DecimalFormat formatter = new DecimalFormat("###,###,###.00");
        return formatter.format(total);
    }
}
