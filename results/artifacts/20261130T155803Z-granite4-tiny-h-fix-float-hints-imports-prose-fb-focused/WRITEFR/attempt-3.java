import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) throws Exception {
        Path inFile = Path.of("INFILE");
        Path outFile = Path.of("OUTFILE");

        try (BufferedReader inReader = Files.newBufferedReader(inFile);
             BufferedWriter outWriter = Files.newBufferedWriter(outFile)) {

            String line;
            while ((line = inReader.readLine()) != null) {
                String id = line.substring(0, 4).trim();
                int qty = Integer.parseInt(line.substring(4, 7).trim());
                BigDecimal price = new BigDecimal(line.substring(7, 12).trim());

                BigDecimal value = price.multiply(new BigDecimal(qty));
                String outLine = String.format("%-4s%-3d%-2s%-2s%-15.2f",
                        id, qty, "  ", "  ", value);

                outWriter.write(outLine);
                outWriter.newLine();
            }
        }

        Path countPath = outFile.resolveSibling("OUT-COUNT");
        int count = Files.lines(outFile).count();
        BufferedWriter countWriter = Files.newBufferedWriter(countPath);
        countWriter.write("WRITTEN " + count);
        countWriter.newLine();
        countWriter.close();
    }
}
