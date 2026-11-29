import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Main {
    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String line = reader.readLine();
        if (line == null || line.isEmpty()) {
            line = "";
        }
        line = line.concat("        ".substring(line.length())); // pad to record length

        byte[] inAmtBytes = new byte[8];
        System.arraycopy(line.getBytes(), 0, inAmtBytes, 0, 8);
        BigDecimal inAmt = new BigDecimal(new String(inAmtBytes));
        inAmt = inAmt.setScale(2, RoundingMode.HALF_UP);

        byte[] outMinusBytes = new byte[10];
        byte[] outPlusBytes = new byte[10];
        byte[] outTrailBytes = new byte[10];
        byte[] outCrBytes = new byte[10];
        byte[] outDbBytes = new byte[10];
        byte[] outFloatBytes = new byte[10];
        byte[] outCurrBytes = new byte[10];

        String outMinus = String.format("%010.2f", Math.abs(inAmt)).replace('.', ',');
        String outPlus = String.format("%010.2f", Math.abs(inAmt)).replace('.', ',');
        String outTrail = String.format("%010.2f", Math.abs(inAmt)).replace('.', ',') + "-";
        String outCr = String.format("%010.2f", Math.abs(inAmt)).replace('.', ',') + "CR";
        String outDb = String.format("%010.2f", Math.abs(inAmt)).replace('.', ',') + "DB";
        String outFloat = "---,--" + String.format("%010.2f", Math.abs(inAmt)).replace('.', ',');
        String outCurr = "$$$,$$"
                + String.format("%010.2f", Math.abs(inAmt)).replace('.', ',')
                .replace(',', '.');

        if (inAmt.signum() < 0) {
            System.arraycopy(outMinusBytes, 0, outMinusBytes, 0, outMinusBytes.length);
        } else {
            System.arraycopy(outPlusBytes, 0, outPlusBytes, 0, outPlusBytes.length);
        }
        if (inAmt.signum() < 0) {
            System.arraycopy(outTrailBytes, 0, outTrailBytes, 0, outTrailBytes.length);
        } else {
            System.arraycopy(outFloatBytes, 0, outFloatBytes, 0, outFloatBytes.length);
        }
        if (inAmt.signum() < 0) {
            System.arraycopy(outCrBytes, 0, outCrBytes, 0, outCrBytes.length);
        } else {
            System.arraycopy(outDbBytes, 0, outDbBytes, 0, outDbBytes.length);
        }
        if (inAmt.signum() < 0) {
            System.arraycopy(outCurrBytes, 0, outCurrBytes, 0, outCurrBytes.length);
        } else {
            System.arraycopy(outFloatBytes, 0, outFloatBytes, 0, outFloatBytes.length);
        }

        System.out.println("MINUS [" + new String(outMinusBytes) + "]");
        System.out.println("PLUS  [" + new String(outPlusBytes) + "]");
        System.out.println("TRAIL [" + new String(outTrailBytes) + "]");
        System.out.println("CR    [" + new String(outCrBytes) + "]");
        System.out.println("DB    [" + new String(outDbBytes) + "]");
        System.out.println("FLOAT [" + new String(outFloatBytes) + "]");
        System.out.println("CURR  [" + new String(outCurrBytes) + "]");
    }
}
