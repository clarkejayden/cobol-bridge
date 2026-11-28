import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws Exception {
        int good = 0;
        int bad = 0;
        BigDecimal net = Pic.fit(BigDecimal.ZERO, "S9(9)V99");
        try (BufferedReader in = Files.newBufferedReader(Path.of("TXNFILE"));
             BufferedWriter goodOut = Files.newBufferedWriter(Path.of("GOODFILE"));
             BufferedWriter badOut = Files.newBufferedWriter(Path.of("BADFILE"))) {
            String line;
            while ((line = in.readLine()) != null) {
                String rec = Pic.show(line, "X(23)");
                String id = rec.substring(0, 6);
                char type = rec.charAt(6);
                BigDecimal amount = Pic.num(rec.substring(7, 17), "S9(7)V99");
                BigDecimal acct = Pic.num(rec.substring(17, 23), "9(6)");
                String reason = "";
                if (type != 'D' && type != 'C') {
                    reason = "BAD TYPE";
                } else if (amount.signum() <= 0) {
                    reason = "AMOUNT NOT POSITIVE";
                } else if (acct.signum() == 0) {
                    reason = "NO ACCOUNT";
                }
                if (reason.isEmpty()) {
                    good++;
                    net = Pic.fit(type == 'C' ? net.add(amount) : net.subtract(amount), "S9(9)V99");
                    goodOut.write(rec + "\n");
                } else {
                    bad++;
                    badOut.write(id + " " + Pic.show(reason, "X(20)") + " "
                            + Pic.show(amount, "-Z,ZZZ,ZZ9.99") + "\n");
                }
            }
        }
        System.out.print("ACCEPTED " + Pic.show(good, "ZZ,ZZ9") + "\n");
        System.out.print("REJECTED " + Pic.show(bad, "ZZ,ZZ9") + "\n");
        System.out.print("NET      " + Pic.show(net, "-ZZZ,ZZZ,ZZ9.99") + "\n");
    }
}
