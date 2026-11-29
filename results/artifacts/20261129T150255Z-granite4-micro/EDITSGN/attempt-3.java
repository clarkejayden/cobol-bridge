import java.math.BigDecimal;
import java.math.RoundingMode;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class Main {

    public static void main(String[] args) throws Exception {
        // Read one line from standard input, pad with spaces to the record length (8)
        String line = new BufferedReader(new InputStreamReader(System.in)).readLine();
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
        BigDecimal outMinus = inAmtValue.abs().setScale(2, RoundingMode.HALF_UP);
        BigDecimal outPlus = inAmtValue.setScale(2, RoundingMode.HALF_UP);
        BigDecimal outTrail = inAmtValue.setScale(2, RoundingMode.HALF_UP);
        BigDecimal outCR = inAmtValue.setScale(2, RoundingMode.HALF_UP);
        BigDecimal outDB = inAmtValue.setScale(2, RoundingMode.HALF_UP);
        BigDecimal outFloat = inAmtValue.setScale(2, RoundingMode.HALF_UP);
        BigDecimal outCurr = inAmtValue.setScale(2, RoundingMode.HALF_UP);

        // Apply the sign to the appropriate fields
        outMinus = outMinus.multiply(new BigDecimal(sign));
        outPlus = outPlus.multiply(new BigDecimal(sign));
        outTrail = outTrail.multiply(new BigDecimal(sign));
        outCR = outCR.multiply(new BigDecimal(sign));
        outDB = outDB.multiply(new BigDecimal(sign));
        outFloat = outFloat.multiply(new BigDecimal(sign));
        outCurr = outCurr.multiply(new BigDecimal(sign));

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
