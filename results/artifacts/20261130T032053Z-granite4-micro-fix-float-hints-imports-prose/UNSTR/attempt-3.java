public class Main {

    public static void main(String[] args) throws Exception {
        // Read one line from standard input, pad with spaces to the record length (30)
        String line = new java.io.BufferedReader(
                new java.io.InputStreamReader(System.in)).readLine();
        if (line == null) {
            line = "";
        }
        line = java.util.Arrays.stream(line.trim().split("\\s*"))
                .map(String::trim)
                .toArray(String[]::new);
        while (line.length < 30) {
            line = java.util.Arrays.copyOf(line, line.length + 1);
        }

        // Declare working fields with the same PIC as COBOL
        java.math.BigDecimal wsA = new java.math.BigDecimal("0");
        java.math.BigDecimal wsB = new java.math.BigDecimal("0");
        java.math.BigDecimal wsC = new java.math.BigDecimal("0");
        int wsN = 0;

        // Split the input line by comma (",")
        String[] fields = line.split(",");

        // Copy fields into wsA, wsB, wsC, and tally the number of fields
        wsA = fields.length > 0 ? new java.math.BigDecimal(fields[0]) : wsA;
        wsB = fields.length > 1 ? new java.math.BigDecimal(fields[1]) : wsB;
        wsC = fields.length > 2 ? new java.math.BigDecimal(fields[2]) : wsC;
        wsN = fields.length;

        // Display the results
        System.out.println(wsA);
        System.out.println(wsB);
        System.out.println(wsC);
        System.out.println(wsN);
    }
}
