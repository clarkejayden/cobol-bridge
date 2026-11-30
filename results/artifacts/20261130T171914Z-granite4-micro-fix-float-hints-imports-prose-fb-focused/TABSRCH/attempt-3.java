public class Main {

    public static void main(String[] args) throws Exception {
        // Read one line from standard input, pad with spaces to the record length (2)
        String line = new java.io.BufferedReader(
                new java.io.InputStreamReader(System.in)).readLine();
        if (line == null || line.length() < 2) {
            line = line + "  ";
        }

        // Slice fields by the offsets given
        String inCode = line.substring(0, 2);

        // Define the table entries with fixed values for each state code and rate
        String[][] tableData = {
                {"NY", "0400"},
                {"NJ", "0663"},
                {"CA", "0725"},
                {"TX", "0625"}
        };

        // Redefined from WS-TABLE-DATA, containing WS-STATE and WS-RATE for each state
        java.math.BigDecimal[] table = new java.math.BigDecimal[tableData.length];

        // Business Logic
        java.math.BigDecimal outRate = null;

        // Perform a search on the WS-ENTRY for the matching WS-STATE equal to the IN-CODE
        for (int i = 0; i < tableData.length; i++) {
            if (inCode.equals(tableData[i][0])) {
                table[i] = new java.math.BigDecimal(tableData[i][1]);
                outRate = table[i];
                break;
            }
        }

        // Display the result
        if (outRate != null) {
            System.out.print("STATE " + inCode + " RATE ");
            System.out.println(outRate.setScale(4, java.math.RoundingMode.HALF_UP));
        } else {
            System.out.print("STATE " + inCode + " NOT FOUND ");
            System.out.println("RATE");
        }
    }
}
