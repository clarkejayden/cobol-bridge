import java.io.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.util.*;

public class Main {

    public static void main(String[] args) throws Exception {
        // Define the input file
        Path inputFile = Path.of("INFILE");
        // Define the output files
        Path outputFile = Path.of("OUTFILE");

        // Create the input and output files if they don't exist
        Files.createFile(inputFile);
        Files.createFile(outputFile);

        // Initialize variables
        boolean eof = false;
        BigDecimal totalCount = BigDecimal.ZERO;
        int recordCount = 0;
        String lastId = "     ";

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(Files.newInputStream(inputFile)));
             BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {

            // Read each line until end of file
            String line;
            while ((line = reader.readLine()) != null) {
                // Pad the line to the record length (11 characters)
                line = String.format("%11s", line).trim();

                // Extract fields from the record
                String id = line.substring(0, 4);
                BigDecimal amount = new BigDecimal(line.substring(4, 11));

                // Increment record count and add amount to total
                recordCount++;
                totalCount = totalCount.add(amount);

                // Store the last ID
                lastId = id;

                // Write the record to the output file
                writer.write(id + amount);
                writer.newLine();
            }

            // Set eof flag
            eof = true;

            // Write the results to the console
            System.out.println("RECORDS " + recordCount);
            System.out.println("TOTAL   " + totalCount);
            System.out.println("LAST    [" + lastId + "]");
        }
    }
}
