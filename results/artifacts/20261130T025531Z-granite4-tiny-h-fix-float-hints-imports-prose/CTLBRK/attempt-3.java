import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

public class Main {
    public static void main(String[] args) throws Exception {
        Path inFile = Paths.get("INFILE");
        Path outFile = Paths.get("OUTFILE");

        try (Stream<String> stream = Files.lines(inFile);
             BufferedWriter writer = Files.newBufferedWriter(outFile)) {
            String prevDept = "";
            BigDecimal subTotal = BigDecimal.ZERO;
            BigDecimal grandTotal = BigDecimal.ZERO;

            for (String line : stream) {
                processRecord(line, prevDept, subTotal, grandTotal, writer);
                prevDept = line.substring(0, 2).trim();
                subTotal = BigDecimal.ZERO;
            }

            if (!prevDept.equals("")) {
                printSub(writer, prevDept, subTotal, grandTotal);
            }

            writer.write("GRAND      " + grandTotal.stripTrailingZeros().toPlainString());
        }
    }

    private static void processRecord(String line, String prevDept, BigDecimal subTotal, BigDecimal grandTotal, BufferedWriter writer) throws IOException {
        if (!line.equals(" ")) {
            if (!line.substring(0, 2).trim().equals(prevDept) && !prevDept.equals("")) {
                printSub(writer, prevDept, subTotal, grandTotal);
                subTotal = BigDecimal.ZERO;
            }
            grandTotal = grandTotal.add(new BigDecimal(line.substring(2, 8).trim()));
            subTotal = subTotal.add(new BigDecimal(line.substring(2, 8).trim()));
        }
    }

    private static void printSub(BufferedWriter writer, String dept, BigDecimal sub, BigDecimal grand) throws IOException {
        writer.write("DEPT " + dept + " " + sub.stripTrailingZeros().toPlainString() + "\n");
        sub = BigDecimal.ZERO;
    }
}
