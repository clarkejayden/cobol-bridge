import java.math.BigDecimal;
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

        int goodCount = 0;
        int badCount = 0;
        BigDecimal net = BigDecimal.ZERO;
        StringBuilder badLines = new StringBuilder();

        if (!txnLines.isEmpty()) {
            Files.createFile(goodFile);
            Files.createFile(badFile);

            for (String line : txnLines) {
                line = line.trim();
                if (line.length() < 23) {
                    line = String.format("%-23s", line);
                }

                String txnId = line.substring(0, 6);
                char txnType = line.charAt(6);
                BigDecimal txnAmount = Pic.num(line.substring(7, 17), "9(6)V99");
                int txnAcct = Pic.num(line.substring(17, 23), "9(6)").intValue();

                if (txnType != 'D' && txnType != 'C') {
                    badCount++;
                    badLines.append(txnId).append("BAD TYPE\n");
                    continue;
                }

                if (txnAmount.compareTo(BigDecimal.ZERO) <= 0) {
                    badCount++;
                    badLines.append(txnId).append("AMOUNT NOT POSITIVE\n");
                    continue;
                }

                if (txnAcct == 0) {
                    badCount++;
                    badLines.append(txnId).append("NO ACCOUNT\n");
                    continue;
                }

                if (txnType == 'C') {
                    net = net.add(txnAmount);
                } else {
                    net = net.subtract(txnAmount);
                }

                goodCount++;
                Files.write(goodFile, (line + "\n").getBytes());
            }

            Files.write(badFile, badLines.toString().getBytes());
        }

        if (goodCount > 0 || badCount > 0 || !net.equals(BigDecimal.ZERO)) {
            System.out.println("ACCEPTED " + String.format("%03d", goodCount));
            System.out.println("REJECTED " + String.format("%03d", badCount));
            System.out.println("NET      " + Pic.show(net, "ZZZ,ZZZ,ZZ9.99"));
        }

        txnFile.toFile().deleteOnExit();
        goodFile.toFile().deleteOnExit();
        badFile.toFile().deleteOnExit();
    }
}
