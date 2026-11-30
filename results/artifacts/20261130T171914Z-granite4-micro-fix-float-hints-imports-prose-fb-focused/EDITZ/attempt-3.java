import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;

public class Main {

    public static void main(String[] args) throws Exception {
        // Read one line from standard input, pad with spaces to ensure record length of 11
        String line = new java.io.BufferedReader(
                new java.io.InputStreamReader(System.in)).readLine();
        if (line == null) {
            line = "          ";
        }

        // Define offsets and lengths for the input fields
        int inAmtOffset = 0;
        int inAmtLength = 6;
        int inNOffset = 8;
        int inNLength = 3;

        // Extract IN-AMT and IN-N from the input line
        String inAmtStr = line.substring(inAmtOffset, inAmtOffset + inAmtLength);
        String inNStr = line.substring(inNOffset, inNOffset + inNLength);

        // Convert to BigDecimal for precise arithmetic
        BigDecimal inAmt = new BigDecimal(inAmtStr);
        BigDecimal inN = new BigDecimal(inNStr);

        // Define output fields with formatting
        BigDecimal outAmt = inAmt.setScale(2, RoundingMode.HALF_UP);
        BigDecimal outN = inN.setScale(2, RoundingMode.HALF_UP);
        BigDecimal outBlank = inN.setScale(2, RoundingMode.HALF_UP);
        BigDecimal outStars = inAmt.setScale(2, RoundingMode.HALF_UP);

        // Format strings to match COBOL's PIC specifications
        String outAmtFormatted = formatCOBOL(outAmt, "ZZ,ZZ9.99");
        String outNFormatted = formatCOBOL(outN, "ZZ9");
        String outBlankFormatted = formatCOBOL(outBlank, "ZZ9");
        String outStarsFormatted = formatCOBOL(outStars, "ZZ,ZZ9.99");

        // Display the formatted values
        System.out.println("AMOUNT [" + outAmtFormatted + "]");
        System.out.println("COUNT  [" + outNFormatted + "]");
        System.out.println("BLANK  [" + outBlankFormatted + "]");
        System.out.println("STARS  [" + outStarsFormatted + "]");
    }

    private static String formatCOBOL(BigDecimal value, String pic) {
        if (pic.contains("V")) {
            // Handle fields with a decimal point (V)
            return formatWithV(value, pic);
        } else {
            // Handle fields without a decimal point
            DecimalFormat df = new DecimalFormat(pic);
            return df.format(value);
        }
    }

    private static String formatWithV(BigDecimal value, String pic) {
        String formatted = pic.replace("V", String.valueOf(value.remainder(BigDecimal.ONE)));
        int decimalPlaces = pic.chars().filter(ch -> ch == '9').count();
        return formatted.replace("V", String.format("%" + decimalPlaces + "f", value));
    }
}
