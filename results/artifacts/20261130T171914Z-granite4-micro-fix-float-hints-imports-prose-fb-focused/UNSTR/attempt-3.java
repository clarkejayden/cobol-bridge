public class Main {

    public static void main(String[] args) throws Exception {
        // Read one line from standard input, pad with spaces to the record length (30)
        String line = new java.io.BufferedReader(
                new java.io.InputStreamReader(System.in)).readLine();
        if (line == null) {
            line = "";
        }
        line = line.trim().concat("".repeat(30 - line.length()));

        // Declare working fields with the same PIC as COBOL
        String wsA = " ";
        String wsB = " ";
        String wsC = " ";
        int wsN = 0;

        // Split the input line by comma (",")
        String[] fields = line.split(",");

        // Copy fields into wsA, wsB, wsC, and tally the number of fields
        wsA = fields.length > 0 ? fields[0].trim() : wsA;
        wsB = fields.length > 1 ? fields[1].trim() : wsB;
        wsC = fields.length > 2 ? fields[2].trim() : wsC;
        wsN = fields.length;

        // Display the results
        System.out.println("A [" + wsA + "]");
        System.out.println("B [" + wsB + "]");
        System.out.println("C [" + wsC + "]");
        System.out.println("FIELDS " + wsN);
    }
}
