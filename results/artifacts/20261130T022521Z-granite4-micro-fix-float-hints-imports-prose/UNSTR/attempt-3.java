import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;

public class Main {

    public static void main(String[] args) throws Exception {
        // Read one line from standard input, pad with spaces to the record length (30)
        String line = new java.io.BufferedReader(
                new java.io.InputStreamReader(System.in)).readLine();
        if (line == null) {
            line = "";
        }
        line = java.util.StringJoiner.join(" ", java.util.Arrays.asList(line, " ".repeat(30 - line.length())));

        // Declare working fields with the same PIC as COBOL
        BigDecimal wsA = new BigDecimal(" ");
        BigDecimal wsB = new BigDecimal(" ");
        BigDecimal wsC = new BigDecimal(" ");
        int wsN = 0;

        // Split the input line by comma (",")
        String[] fields = line.split(",");

        // Copy fields into wsA, wsB, wsC, and tally the number of fields
        wsA = fields.length > 0 ? new BigDecimal(fields[0]) : wsA;
        wsB = fields.length > 1 ? new BigDecimal(fields[1]) : wsB;
        wsC = fields.length > 2 ? new BigDecimal(fields[2]) : wsC;
        wsN = fields.length;

        // Display the results
        System.out.println(wsA.stripTrailing().toPlainString().rightJustify(8));
        System.out.println(wsB.stripTrailing().toPlainString().rightJustify(8));
        System.out.println(wsC.stripTrailing().toPlainString().rightJustify(8));
        System.out.println(wsN);
    }
}
