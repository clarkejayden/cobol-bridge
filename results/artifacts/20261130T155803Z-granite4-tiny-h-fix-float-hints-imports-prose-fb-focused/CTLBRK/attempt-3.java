import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.BufferedReader;

public class Main {
    public static void main(String[] args) throws Exception {
        Path inFile = Path.of("INFILE");
        Path outFile = Path.of("OUTFILE");

        try (BufferedReader reader = Files.newBufferedReader(inFile);
             BufferedWriter writer = Files.newBufferedWriter(outFile)) {
            String line;
            while ((line = reader.readLine()) != null) {
                processRecord(line, writer);
            }
        }
    }

    private static void processRecord(String line, BufferedWriter writer) throws IOException {
        String dept = line.substring(0, 2).trim();
        String amtStr = line.substring(2, 8).trim();
        BigDecimal amt = new BigDecimal(amtStr);

        if (!line.equals(" ")) {
            if (!dept.equals(WSPrev) && !WSFirst.equals("Y")) {
                printSub(writer, WSPrev, WSSub, WSGrand);
                WSSub = BigDecimal.ZERO;
            }
            WSFirst = "N";
            WSPrev = dept;
            WSSub = WSSub.add(amt);
            WSGrand = WSGrand.add(amt);
        }
    }

    private static void printSub(BufferedWriter writer, String dept, BigDecimal sub, BigDecimal grand) throws IOException {
        writer.write("DEPT " + dept + " " + sub.stripTrailingZeros().toPlainString() + "\n");
        WSSub = BigDecimal.ZERO;
    }

    static String WSFirst = "Y";
    static String WSPrev = "  ";
    static BigDecimal WSSub = BigDecimal.ZERO;
    static BigDecimal WSGrand = BigDecimal.ZERO;

    private static void printGrandTotal(BufferedWriter writer) throws IOException {
        writer.write("GRAND              " + WSGrand.stripTrailingZeros().toPlainString() + "\n");
    }

    public static void mainWithGrandTotal(String[] args) throws Exception {
        Path inFile = Path.of("INFILE");
        Path outFile = Path.of("OUTFILE");

        try (BufferedReader reader = Files.newBufferedReader(inFile);
             BufferedWriter writer = Files.newBufferedWriter(outFile)) {
            String line;
            while ((line = reader.readLine()) != null) {
                processRecord(line, writer);
            }
        }
        printGrandTotal(writer);
    }
}
