import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) throws Exception {
        Path inFilePath = Paths.get("INFILE");
        List<String> lines = Files.readAllLines(inFilePath);

        if (lines.isEmpty()) {
            System.out.println("RECORDS      0");
            System.out.println("TOTAL           0.00");
            System.out.println("LAST    [    ]");
            return;
        }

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
        String outTotal = wsTotal.toString();

        System.out.println("RECORDS " + outCount);
        System.out.println("TOTAL   " + outTotal);
        System.out.println("LAST    [" + wsLast + "]");
    }
}
