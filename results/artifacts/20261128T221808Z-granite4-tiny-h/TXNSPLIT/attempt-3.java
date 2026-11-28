import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) throws Exception {
        Path txnFile = Path.of("TXNFILE");
        Path goodFile = Path.of("GOODFILE");
        Path badFile = Path.of("BADFILE");

        try (
                BufferedReader txnReader = Files.newBufferedReader(txnFile);
                BufferedWriter goodWriter = Files.newBufferedWriter(goodFile);
                BufferedWriter badWriter = Files.newBufferedWriter(badFile);
        ) {
            String line;
            while ((line = txnReader.readLine()) != null) {
                String lineUp = line.toUpperCase();
                String txnId = lineUp.substring(0, 6).trim();
                char txnType = lineUp.charAt(6);
                BigDecimal txnAmount = new BigDecimal(lineUp.substring(7, 17));
                int txnAcct = Integer.parseInt(lineUp.substring(17, 23));

                String reason = "";
                if (txnType != 'D' && txnType != 'C') {
                    reason = "BAD TYPE";
                } else if (txnAmount.signum() <= 0) {
                    reason = "AMOUNT NOT POSITIVE";
                } else if (txnAcct == 0) {
                    reason = "NO ACCOUNT";
                }

                if (reason.isEmpty()) {
                    BigDecimal net = new BigDecimal(0);
                    if (txnType == 'C') {
                        net = net.add(txnAmount);
                    } else {
                        net = net.subtract(txnAmount);
                    }
                    goodWriter.write(txnId);
                    goodWriter.write(" ");
                    goodWriter.write(txnType == 'C' ? "+" : "-");
                    goodWriter.format("%10s", txnAmount.stripTrailingZeros());
                    goodWriter.newLine();
                    System.out.printf("ACCEPTED %s%n", txnId);
                } else {
                    badWriter.write(txnId);
                    badWriter.write(" ");
                    badWriter.write(reason);
                    badWriter.write(" ");
                    badWriter.format("%10s", txnAmount.stripTrailingZeros());
                    badWriter.newLine();
                    System.out.printf("REJECTED %s %s %s%n", txnId, reason, txnAmount);
                }
            }
        }

        System.out.printf("ACCEPTED %d%n", Files.lines(goodFile).count());
        System.out.printf("REJECTED %d%n", Files.lines(badFile).count());
        BigDecimal net = new BigDecimal(Files.lines(badFile).mapToDouble(line -> new BigDecimal(line.substring(line.length() - 10, line.length() - 3))).sum());
        net = net.subtract(new BigDecimal(Files.lines(goodFile).mapToDouble(line -> new BigDecimal(line.substring(line.length() - 10, line.length() - 3))).sum()));
        System.out.printf("NET      %10s%n", net.stripTrailingZeros());
    }
}
