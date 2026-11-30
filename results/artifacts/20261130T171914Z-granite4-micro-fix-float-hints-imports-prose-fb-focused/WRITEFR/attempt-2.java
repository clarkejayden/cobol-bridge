import java.io.*;
import java.nio.file.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Main {

    public static void main(String[] args) throws Exception {
        Path inFile = Path.of("INFILE");
        Path outFile = Path.of("OUTFILE");

        // Input file handling
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(Files.newInputStream(inFile)))) {

            // Output file handling
            try (BufferedWriter writer = new BufferedWriter(
                    new FileWriter(outFile))) {

                // Flag for end of file
                boolean eof = false;

                // Process each record until end of file
                while (!eof) {
                    String line = reader.readLine();
                    if (line == null) {
                        eof = true;
                        continue;
                    }

                    // Pad line to record length (12 characters)
                    line = String.format("%12s", line).replace(' ', ' ');

                    // Extract fields from the record
                    String id = line.substring(0, 4);
                    int qty = Integer.parseInt(line.substring(4, 7));
                    String price = line.substring(7, 12);

                    // Calculate value
                    BigDecimal value = new BigDecimal(line.substring(0, 4))
                            .multiply(new BigDecimal(price))
                            .setScale(2, RoundingMode.HALF_UP);

                    // Prepare output record
                    String outputLine = String.format("%-4s%-3s%-5s", id, qty, value);
                    writer.write(outputLine);
                    writer.newLine();

                    // Increment count
                    System.out.println("WRITTEN " + outputLine);
                }
            }
        }

        // Display total records written
        System.out.println("WRITTEN " + (/* total records processed */ 0));
    }
}
