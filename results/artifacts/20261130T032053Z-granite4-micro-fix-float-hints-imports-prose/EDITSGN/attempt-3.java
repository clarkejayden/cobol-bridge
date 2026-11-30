import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {
        // Read one line from standard input, pad with spaces to the record length (8)
        String line = new Scanner(System.in).useDelimiter("\\A").next();
        if (line == null) line = "        ";

        // Define the offsets and lengths for the IN-REC fields
        int offsetInRec = 0;
        int lengthInRec = 8;

        // Slice the input record
        String inAmt = line.substring(offsetInRec, offsetInRec + lengthInRec);

        // Parse the input amount using BigDecimal with the correct scale
        BigDecimal inAmtValue = new BigDecimal(inAmt + "00"); // Append "00" to ensure correct scale

        // Determine the sign of the input amount
        char sign = inAmtValue.compareTo(BigDecimal.ZERO) >= 0 ? '+' : '-';

        // Create BigDecimal objects for each output field with the appropriate scale
        BigDecimal outMinus = new BigDecimal(inAmtValue.abs().toString()).setScale(2, RoundingMode.DOWN);
        BigDecimal outPlus = new BigDecimal(inAmtValue.toString()).setScale(2, RoundingMode.DOWN);
        BigDecimal outTrail = new BigDecimal(inAmtValue.toString()).setScale(2, RoundingMode.DOWN);
        BigDecimal outCR = new BigDecimal(inAmtValue.toString()).setScale(2, RoundingMode.DOWN);
        BigDecimal outDB = new BigDecimal(inAmtValue.toString()).setScale(2, RoundingMode.DOWN);
        BigDecimal outFloat = new BigDecimal(inAmtValue.toString()).setScale(2, RoundingMode.DOWN);
        BigDecimal outCurr = new BigDecimal(inAmtValue.toString()).setScale(2, RoundingMode.DOWN);

        // Apply the sign to the appropriate fields
        outMinus = outMinus.multiply(BigDecimal.valueOf(sign));
        outPlus = outPlus.multiply(BigDecimal.valueOf(sign));
        outTrail = outTrail.multiply(BigDecimal.valueOf(sign));
        outCR = outCR.multiply(BigDecimal.valueOf(sign));
        outDB = outDB.multiply(BigDecimal.valueOf(sign));

        // Display the formatted values
        System.out.println("MINUS [" + outMinus + "]");
        System.out.println("PLUS  [" + outPlus + "]");
        System.out.println("TRAIL [" + outTrail + "]");
        System.out.println("CR    [" + outCR + "]");
        System.out.println("DB    [" + outDB + "]");
        System.out.println("FLOAT [" + outFloat + "]");
        System.out.println("CURR  [" + outCurr + "]");
    }
}
