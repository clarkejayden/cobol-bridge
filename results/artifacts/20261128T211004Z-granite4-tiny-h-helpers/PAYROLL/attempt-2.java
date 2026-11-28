import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Main {
    public static void main(String[] args) throws IOException {
        String line = new BufferedReader(new InputStreamReader(System.in)).readLine();
        if (line == null || line.isEmpty()) {
            line = "";
        }
        line = line.concat(" ".repeat(16 - line.length()));

        char[] inEmpId = line.substring(0, 6).toCharArray();
        char inStatus = line.charAt(6);
        char[] inHours = line.substring(7, 11).toCharArray();
        char[] inRate = line.substring(11, 16).toCharArray();

        int empIdLength = 6;
        int statusLength = 1;
        int hoursLength = 4;
        int rateLength = 5;

        String inEmpIdStr = new String(inEmpId);
        char inStatusStr = inStatus;
        int inHoursInt = Integer.parseInt(new String(inHours));
        int inRateInt = Integer.parseInt(new String(inRate));

        String outHoursStr = "";
        String outAmtStr = "";
        String outNetStr = "";

        if (inStatusStr != 'F' && inStatusStr != 'P' && inStatusStr != 'C') {
            System.out.println("EMPLOYEE " + inEmpIdStr + " REJECTED: BAD STATUS [" + inStatusStr + "]");
            System.exit(0);
        }

        int regHours = 0;
        int otHours = 0;

        if (inHoursInt > 40) {
            regHours = 40;
            otHours = inHoursInt - 40;
        } else {
            regHours = inHoursInt;
            otHours = 0;
        }

        BigDecimal wsRegHours = BigDecimal.valueOf(regHours);
        BigDecimal wsOtHours = BigDecimal.valueOf(otHours);
        BigDecimal wsGross = BigDecimal.ZERO;
        BigDecimal wsTax = BigDecimal.ZERO;
        BigDecimal wsBenefits = BigDecimal.ZERO;

        if (inStatusStr == 'C') {
            wsGross = wsOtHours.multiply(BigDecimal.valueOf(inRateInt / 100.0));
        } else {
            BigDecimal rate = BigDecimal.valueOf(inRateInt / 100.0);
            BigDecimal regRate = BigDecimal.valueOf(inRateInt / 100.0);
            BigDecimal otRate = BigDecimal.valueOf(inRateInt / 100.0).multiply(BigDecimal.valueOf(1.5));
            wsGross = wsRegHours.multiply(regRate).add(wsOtHours.multiply(otRate));
        }

        if (inStatusStr == 'C') {
            wsTax = BigDecimal.ZERO;
        } else {
            BigDecimal grossCopy = wsGross;
            BigDecimal tax;
            if (grossCopy.compareTo(BigDecimal.valueOf(500)) <= 0) {
                tax = grossCopy.multiply(BigDecimal.valueOf(0.10));
            } else if (grossCopy.compareTo(BigDecimal.valueOf(1500)) <= 0) {
                tax = BigDecimal.valueOf(50)
                        .add(grossCopy.subtract(BigDecimal.valueOf(500)).multiply(BigDecimal.valueOf(0.20)));
            } else {
                tax = BigDecimal.valueOf(250)
                        .add(grossCopy.subtract(BigDecimal.valueOf(1500)).multiply(BigDecimal.valueOf(0.30)));
            }
            wsTax = tax;
        }

        BigDecimal[] benefits = {BigDecimal.valueOf(45.50), BigDecimal.valueOf(12.25), BigDecimal.ZERO};
        wsBenefits = benefits[inStatusStr == 'F' ? 0 : inStatusStr == 'P' ? 1 : 2];

        BigDecimal wsNet = wsGross.subtract(wsTax).subtract(wsBenefits);

        outHoursStr = String.format("%3d.%1d", regHours, inHoursInt - regHours);
        outAmtStr = String.format("%7.2f", wsGross);
        outNetStr = String.format("-%7.2f", wsNet);

        System.out.println("EMPLOYEE  " + inEmpIdStr + "  STATUS " + inStatusStr);
        System.out.println("REG HOURS " + outHoursStr);
        System.out.println("OT HOURS  " + outHoursStr);
        System.out.println("GROSS     " + outAmtStr);
        System.out.println("TAX       " + outAmtStr);
        System.out.println("BENEFITS  " + outAmtStr);
        System.out.println("NET PAY  " + outNetStr);
    }

    static BigDecimal num(String text, String pic) {
        return BigDecimal.valueOf(Integer.parseInt(text.replaceAll("[^0-9]", "")), pic.indexOf('V') != -1
                ? Integer.parseInt(pic.substring(pic.indexOf('V') + 1)) : 2);
    }

    static BigDecimal fit(BigDecimal v, String pic) {
        return BigDecimal.valueOf(Integer.parseInt(pic.replaceAll("[^0-9]", ""))).setScale(pic.indexOf('V') != -1
                ? Integer.parseInt(pic.substring(pic.indexOf('V') + 1)) : 2, RoundingMode.HALF_UP)
                .multiply(v.signum());
    }

    static boolean overflows(BigDecimal v, String pic, boolean rounded) {
        return v.compareTo(fit(v, pic)) != 0 || (rounded && v.signum() != fit(v, pic).signum());
    }

    static String show(BigDecimal v, String pic) {
        return String.format(pic, v.signum() < 0 ? v.negate() : v).replace('+', ' ').trim();
    }

    static String show(long v, String pic) {
        return String.format(pic, v).replace('+', ' ').trim();
    }

    static String show(String s, String pic) {
        return String.format(pic, s).replace('+', ' ').trim();
    }
}
