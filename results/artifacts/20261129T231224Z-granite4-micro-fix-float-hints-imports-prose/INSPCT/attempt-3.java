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
        java.math.BigInteger bigCountA = new java.math.BigInteger(String.valueOf(countA));
        java.math.BigInteger bigLeadSpace = new java.math.BigInteger(String.valueOf(leadSpace));
        java.math.BigInteger bigWork = new java.math.BigInteger(work);

        // Replace "A" with "*" and convert "BN" to "XY"
        java.lang.StringBuilder sb = new java.lang.StringBuilder(work);
        for (int i = 0; i < sb.length(); i++) {
            if (sb.charAt(i) == 'A') {
                sb.setCharAt(i, '*');
            }
        }
        sb.replace(0, 2, "XY");

        // Display results
        System.out.println("A COUNT " + bigCountA);
        System.out.println("LEADING " + bigLeadSpace);
        System.out.println("RESULT  [" + sb.toString() + "]");

    }

}
