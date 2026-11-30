public class Main {

    public static void main(String[] args) throws Exception {
        // Read one line from standard input, pad with spaces to the record length (16)
        String line = new java.io.BufferedReader(
                new java.io.InputStreamReader(System.in)).readLine();
        if (line == null) {
            line = "";
        }
        line = java.util.StringJoiner.join(" ", java.util.Arrays.asList(line.split(" ", -1)));
        line = java.util.StringJoiner.join(" ", java.util.Arrays.asList(line.split(" ", 16)));

        // Declare and initialize working fields
        java.math.BigDecimal wsShort = new java.math.BigDecimal("0");
        java.math.BigDecimal wsLong = new java.math.BigDecimal("0");
        java.math.BigDecimal wsRight = new java.math.BigDecimal("0");
        java.math.BigDecimal wsSmall = new java.math.BigDecimal("0");

        // Move IN-NAME to WS-SHORT, WS-LONG, WS-RIGHT
        wsShort = new java.math.BigDecimal(line.substring(0, 4).trim());
        wsLong = new java.math.BigDecimal(line.substring(0, 14).trim());
        wsRight = new java.math.BigDecimal(line.substring(0, 12).trim());

        // Move IN-NUM to WS-SMALL
        wsSmall = new java.math.BigDecimal(line.substring(10, 16).trim());

        // Display results
        System.out.println("SHORT [" + wsShort + "]");
        System.out.println("LONG  [" + wsLong + "]");
        System.out.println("RIGHT [" + wsRight + "]");
        System.out.println("SMALL " + wsSmall);
    }
}
