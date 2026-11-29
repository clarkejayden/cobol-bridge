public class Main {

    public static void main(String[] args) throws Exception {
        // Read one line from standard input, pad with spaces to the record length of 20
        String line = new java.io.BufferedReader(
                new java.io.InputStreamReader(System.in)).readLine();
        if (line == null) {
            line = "";
        }
        line = java.lang.String.format("%20s", line).replace(' ', ' ');

        // Declare fields with the same offsets and lengths as in COBOL
        String inText = line.substring(0, 20);
        int countA = 0;
        int leadSpace = 0;
        String work = line.substring(0, 20);

        // Count occurrences of "A" and leading spaces
        for (int i = 0; i < inText.length(); i++) {
            if (i == 0 && inText.charAt(i) == ' ') {
                leadSpace++;
            }
            if (inText.charAt(i) == 'A') {
                countA++;
            }
        }

        // Replace "A" with "*" and convert "BN" to "XY"
        java.math.BigDecimal bigCountA = new java.math.BigDecimal(countA);
        java.math.BigDecimal bigLeadSpace = new java.math.BigDecimal(leadSpace);
        java.math.BigDecimal bigWork = new java.math.BigDecimal(work);

        bigWork = bigWork.remainder(new java.math.BigDecimal("BN")).add(new java.math.BigDecimal("XY"));

        // Display results
        System.out.println("A COUNT " + bigCountA);
        System.out.println("LEADING " + bigLeadSpace);
        System.out.println("RESULT  [" + bigWork + "]");

    }

}
