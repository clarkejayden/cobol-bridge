import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws Exception {
        Path inFile = Path.of("INFILE");
        Path outFile = Path.of("OUTFILE");

        int recordLength = 11;
        int inIdLength = 4;
        int inAmtLength = 7;

        int recordsCount = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;
        String lastIdentifier = "";

        try (BufferedReader reader = Files.newBufferedReader(inFile)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.length() < recordLength) {
                    line = String.format("%-" + recordLength + "s", line);
                }
                String inId = line.substring(0, inIdLength);
                BigDecimal inAmt = new BigDecimal(line.substring(inIdLength, inAmtLength));
                recordsCount++;
                totalAmount = totalAmount.add(inAmt);
                lastIdentifier = inId;
            }
        } catch (IOException e) {
            System.out.println("Error reading input file: " + e.getMessage());
            System.exit(1);
        }

        try {
            Files.writeString(outFile.resolve("OUTFILE"), "RECORDS " + recordsCount + "\n");
            Files.writeString(outFile.resolve("OUTFILE"), "TOTAL   " + totalAmount + "\n");
            Files.writeString(outFile.resolve("OUTFILE"), "LAST    [" + lastIdentifier + "]\n");
        } catch (IOException e) {
            System.out.println("Error writing output file: " + e.getMessage());
            System.exit(1);
        }
    }
}
