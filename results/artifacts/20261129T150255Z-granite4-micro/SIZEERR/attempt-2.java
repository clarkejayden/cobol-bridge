public class Main {

    public static void main(String[] args) throws Exception {
        // Read one line from standard input, pad with spaces to ensure record length of 6
        String line = new java.io.BufferedReader(
                new java.io.InputStreamReader(System.in)).readLine();
        if (line == null) line = "";

        // Pad input to ensure record length of 6 characters
        line = line.substring(0, 6).trim();
        String IN_A = line.substring(0, 3).trim();
        String IN_B = line.substring(3, 6).trim();

        // Convert input strings to BigDecimal with scale 0
        java.math.BigDecimal inA = new java.math.BigDecimal(IN_A);
        java.math.BigDecimal inB = new java.math.BigDecimal(IN_B);

        // Perform addition and handle potential overflow
        java.math.BigDecimal sum = inA.add(inB);
        java.math.BigDecimal sumOk = sum.equals(java.math.BigDecimal.ZERO) ? sum : java.math.BigDecimal.ZERO;
        java.math.BigDecimal sumOverflow = sum.subtract(sumOk);
        String sumDisplay = sumOverflow == java.math.BigDecimal.ZERO ? "SUM OK" : "SUM OVERFLOW";
        System.out.println("SUM " + sumDisplay);

        // Perform multiplication and handle potential overflow
        java.math.BigDecimal product = inA.multiply(inB);
        java.math.BigDecimal productOk = product.equals(java.math.BigDecimal.ZERO) ? product : java.math.BigDecimal.ZERO;
        java.math.BigDecimal productOverflow = product.subtract(productOk);
        String productDisplay = productOverflow == java.math.BigDecimal.ZERO ? "PRODUCT OK" : "PRODUCT OVERFLOW";
        System.out.println("PRODUCT " + productDisplay);
    }
}
