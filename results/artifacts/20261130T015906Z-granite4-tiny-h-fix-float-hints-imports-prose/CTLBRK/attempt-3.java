import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Main {
    public static void main(String[] args) throws Exception {
        Path inFile = Paths.get("INFILE");
        Path outFile = Paths.get("OUTFILE");

        try (Stream<String> lines = Files.lines(inFile);
             BufferedWriter writer = Files.newBufferedWriter(outFile)) {
            String prevDept = "";
            BigDecimal subTotal = BigDecimal.ZERO;
            BigDecimal grandTotal = BigDecimal.ZERO;

            lines.forEach(line -> {
                String dept = line.substring(0, 2).trim();
                BigDecimal amount = new BigDecimal(line.substring(2, 8).trim());

                if (!line.isEmpty() && !dept.equals(prevDept) && !prevDept.isEmpty()) {
                    printSub(writer, prevDept, subTotal, grandTotal);
                    subTotal = BigDecimal.ZERO;
                }

                prevDept = dept;
                subTotal = subTotal.add(amount);
                grandTotal = grandTotal.add(amount);
            });

            if (!prevDept.isEmpty()) {
                printSub(writer, prevDept, subTotal, grandTotal);
            }

            writer.write("GRAND      " + grandTotal.stripTrailingZeros().toPlainString() + "\n");
        }
    }

    private static void printSub(BufferedWriter writer, String dept, BigDecimal sub, BigDecimal grand) throws IOException {
        writer.write("DEPT " + dept + " " + sub.stripTrailingZeros().toPlainString() + "\n");
        sub = BigDecimal.ZERO;
    }
}
