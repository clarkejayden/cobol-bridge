import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        Path txnFile = Paths.get("TXNFILE");
        Path goodFile = Paths.get("GOODFILE");
        Path badFile = Paths.get("BADFILE");

        List<String> txnLines = Files.readAllLines(txnFile);
        Files.createFile(goodFile);
        Files.createFile(badFile);

        int goodCount = 0;
        int badCount = 0;
        BigDecimal netMovement = BigDecimal.ZERO;

        if (!txnLines.isEmpty()) {
            for (String line : txnLines) {
                line = line.trim().substring(0, 23).concat("                ");
                String txnId = line.substring(0, 6);
                char txnType = line.charAt(6);
                BigDecimal txnAmount = new BigDecimal(line.substring(7, 17).trim());
                int txnAcct = Integer.parseInt(line.substring(17, 23).trim());

                if (txnType != 'D' && txnType != 'C') {
                    badCount++;
                    writeBadFile(badFile, txnId, "BAD TYPE", txnAmount);
                } else if (txnAmount.compareTo(BigDecimal.ZERO) <= 0) {
                    badCount++;
                    writeBadFile(badFile, txnId, "AMOUNT NOT POSITIVE", txnAmount);
                } else if (txnAcct == 0) {
                    badCount++;
                    writeBadFile(badFile, txnId, "NO ACCOUNT", txnAmount);
                } else {
                    goodCount++;
                    if (txnType == 'C') {
                        netMovement = netMovement.add(txnAmount);
                    } else {
                        netMovement = netMovement.subtract(txnAmount);
                    }
                    writeGoodFile(goodFile, txnId, txnType, txnAmount);
                }
            }
        }

        System.out.println("ACCEPTED " + String.format("%05d", goodCount));
        System.out.println("REJECTED " + String.format("%05d", badCount));
        System.out.println("NET      " + netMovement.setScale(2, RoundingMode.HALF_UP));

        Files.deleteIfExists(goodFile);
        Files.deleteIfExists(badFile);
    }

    private static void writeGoodFile(Path file, String txnId, char txnType, BigDecimal txnAmount) throws Exception {
        String goodRec = txnId + txnType + txnAmount.setScale(2, RoundingMode.HALF_UP).toString().replace('.', ' ');
        Files.write(file, (goodRec + "\n").getBytes());
    }

    private static void writeBadFile(Path file, String txnId, String reason, BigDecimal txnAmount) throws Exception {
        String badRec = txnId + "                " + reason + "                " + txnAmount.setScale(2, RoundingMode.HALF_UP).toString().replace('.', ' ');
        Files.write(file, (badRec + "\n").getBytes());
    }
}
