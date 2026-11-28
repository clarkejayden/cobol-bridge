import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Main {

    public static void main(String[] args) throws Exception {
        // Define file paths
        String txnFilePath = "TXNFILE";
        String goodFilePath = "GOODFILE";
        String badFilePath = "BADFILE";

        // Open input and output files
        Files.createFile(Paths.get(goodFilePath));
        Files.createFile(Paths.get(badFilePath));

        try (BufferedReader inputReader = new BufferedReader(new FileReader(txnFilePath));
             PrintWriter goodWriter = new PrintWriter(goodFilePath);
             PrintWriter badWriter = new PrintWriter(badFilePath)) {

            int goodCount = 0;
            int badCount = 0;
            BigDecimal net = BigDecimal.ZERO;

            String line;
            while ((line = inputReader.readLine()) != null) {
                processTransaction(line, goodWriter, badWriter, goodCount, badCount, net);
            }

            // Display results
            System.out.println("ACCEPTED " + goodCount);
            System.out.println("REJECTED " + badCount);
            System.out.println("NET      " + net);
        }
    }

    private static void processTransaction(String line, PrintWriter goodWriter, PrintWriter badWriter,
                                           int& goodCount, int& badCount, BigDecimal net) {
        // Pad line to the record length (23 characters)
        String paddedLine = line + "                                                                                ";

        // Extract fields
        String txnId = paddedLine.substring(0, 6);
        String txnType = paddedLine.substring(6, 7);
        BigDecimal txnAmount = new BigDecimal(paddedLine.substring(7, 17));
        BigDecimal txnAcct = new BigDecimal(paddedLine.substring(17, 23));

        // Validate transaction
        String reason = "";
        BigDecimal adjustedAmount = txnAmount;

        if (!txnType.equals("D") && !txnType.equals("C")) {
            reason = "BAD TYPE";
        } else if (txnAmount.compareTo(BigDecimal.ZERO) <= 0) {
            reason = "AMOUNT NOT POSITIVE";
        } else if (txnAcct.compareTo(BigDecimal.ZERO) == 0) {
            reason = "NO ACCOUNT";
        }

        if (reason.isEmpty()) {
            // Valid transaction
            goodCount++;
            if (txnType.equals("C")) {
                net = net.add(txnAmount);
            } else {
                net = net.subtract(txnAmount);
            }
            goodWriter.println(paddedLine);
        } else {
            // Invalid transaction
            badCount++;
            badWriter.println(paddedLine);
        }
    }
}
