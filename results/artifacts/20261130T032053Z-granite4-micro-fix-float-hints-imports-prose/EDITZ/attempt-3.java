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
        String outAmtFormatted = String.format("%,9.2f", outAmt);
        String outNFormatted = String.format("%,9.2f", outN);
        String outBlankFormatted = String.format("%,9.2f", outBlank);
        String outStarsFormatted = String.format("%,9.2f", outStars);

        // Adjust formatting to match COBOL's zero suppression and comma insertion
        DecimalFormat outAmtZeroFormat = new DecimalFormat("#,##0.00");
        DecimalFormat outNZeroFormat = new DecimalFormat("#,##0");
        DecimalFormat outBlankZeroFormat = new DecimalFormat("#,##0");
        DecimalFormat outStarsZeroFormat = new DecimalFormat("#,##0.00");

        outAmtFormatted = outAmtZeroFormat.format(outAmt);
        outNFormatted = outNZeroFormat.format(outN);
        outBlankFormatted = outBlankZeroFormat.format(outBlank);
        outStarsFormatted = outStarsZeroFormat.format(outStars);

        // Display the formatted values
        System.out.println("AMOUNT [" + outAmtFormatted + "]");
        System.out.println("COUNT  [" + outNFormatted + "]");
        System.out.println("BLANK  [" + outBlankFormatted + "]");
        System.out.println("STARS  [" + outStarsFormatted + "]");
    }
}
