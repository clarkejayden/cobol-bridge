import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws Exception {
        Path empFile = Path.of("EMPFILE");
        Path deptSumFile = Path.of("DEPTSUM");

        try (BufferedReader empReader = Files.newBufferedReader(empFile);
             BufferedReader deptSumReader = Files.newBufferedReader(deptSumFile)) {

            String line;
            while ((line = empReader.readLine()) != null) {
                tallyEmployee(line);
            }
        } catch (IOException e) {
            System.out.println("Error reading input file: " + e.getMessage());
            return;
        }

        try (BufferedReader deptSumWriter = Files.newBufferedWriter(deptSumFile);
             BufferedReader empReader = Files.newBufferedReader(empFile)) {

            String line;
            while ((line = empReader.readLine()) != null) {
                tallyEmployee(line);
            }
        } catch (IOException e) {
            System.out.println("Error reading input file: " + e.getMessage());
            return;
        }

        try (BufferedWriter deptSumWriter = Files.newBufferedWriter(deptSumFile)) {
            for (int i = 1; i <= 4; i++) {
                writeDept(i, deptSumWriter);
            }
        } catch (IOException e) {
            System.out.println("Error writing to output file: " + e.getMessage());
            return;
        }

        if (outN == 0) {
            System.out.println("UNKNOWN DEPT " + outN);
        }
        if (otherStatus == 0) {
            System.out.println("OTHER STATUS " + otherStatus);
        }
    }

    private static void tallyEmployee(String line) {
        String dept = line.substring(20, 23);
        int active = 0;
        int leave = 0;
        int rateSum = 0;
        int other = 0;

        switch (line.substring(32, 33)) {
            case "A":
                active++;
                rateSum += (int) (BigDecimal.valueOf(Double.parseDouble(line.substring(23, 26))))
                        .multiply(BigDecimal.valueOf(100))
                        .setScale(0, RoundingMode.HALF_UP)
                        .intValue();
                break;
            case "L":
                leave++;
                break;
            default:
                other++;
                break;
        }

        switch (dept) {
            case "ENG":
                dcActive[0] += active;
                dcRateSum[0] += rateSum;
                break;
            case "OPS":
                dcActive[1] += active;
                dcRateSum[1] += rateSum;
                break;
            case "FIN":
                dcActive[2] += active;
                dcRateSum[2] += rateSum;
                break;
            case "HR ":
                dcActive[3] += active;
                dcRateSum[3] += rateSum;
                break;
        }

        if (active == 0) {
            wsUnknown++;
        } else if (other != 0) {
            wsOther++;
        }
    }

    private static void writeDept(int i, BufferedWriter deptSumWriter) throws IOException {
        String dept = DEPT_CODES[i - 1];
        int active = dcActive[i - 1];
        int leave = dcLeave[i - 1];
        int rateSum = dcRateSum[i - 1];
        int unknown = wsUnknown;
        int other = wsOther;

        if (active == 0) {
            deptSumWriter.write(dept + " " + "  0 " + "  0 " + "  0.00 " + "NO STAFF" + "\n");
        } else {
            BigDecimal avg = BigDecimal.valueOf(rateSum)
                    .divide(BigDecimal.valueOf(active), 2, RoundingMode.HALF_UP);
            deptSumWriter.write(dept + " " + "  " + active + " " + "  " + leave + " " + "  " + avg + " " + "  " + "\n");
        }
    }

    private static int[] dcActive = new int[4];
    private static int[] dcLeave = new int[4];
    private static int[] dcRateSum = new int[4];
    private static int wsUnknown = 0;
    private static int wsOther = 0;
    private static int outN = 0;
    private static int otherStatus = 0;

    private static String[] DEPT_CODES = {"ENG", "OPS", "FIN", "HR "};
}
