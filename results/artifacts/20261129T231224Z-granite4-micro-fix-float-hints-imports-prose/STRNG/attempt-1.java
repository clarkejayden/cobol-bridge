import java.math.RoundingMode;
public class Main {

    public static void main(String[] args) throws Exception {
        // Read one line from standard input, pad with spaces to the record length
        String line = new java.io.BufferedReader(
                new java.io.InputStreamReader(System.in)).readLine();
        if (line == null) {
            line = "";
        }
        line = String.format("%22s", line).replace(' ', ' ');

        // Fields from the input record
        String inFirst = line.substring(0, 10).trim();
        String inLast = line.substring(10, 22).trim();

        // Working fields
        java.math.BigDecimal wsOut = new java.math.BigDecimal("0");
        int wsPtr = 1;

        // Concatenate inLast, ", ", and inFirst into wsOut
        try {
            wsOut = wsOut.add(new java.math.BigDecimal(inLast)).multiply(new java.math.BigDecimal("100"))
                    .add(new java.math.BigDecimal(inFirst)).setScale(0, java.math.BigDecimal.RoundingMode.HALF_UP);
        } catch (ArithmeticException e) {
            System.out.println("TRUNCATED");
            return;
        }

        // Display the result
        System.out.println("NAME [" + wsOut + "]");
        System.out.println("NEXT " + wsPtr);

    }

}
