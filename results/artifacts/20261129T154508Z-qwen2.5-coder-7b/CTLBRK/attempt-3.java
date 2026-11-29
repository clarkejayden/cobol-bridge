import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        Path inFilePath = Paths.get("INFILE");
        List<String> lines = Files.readAllLines(inFilePath);

        BigDecimal wsSub = BigDecimal.ZERO;
        BigDecimal wsGrand = BigDecimal.ZERO;
        String wsPrev = "";
        boolean wsFirst = true;
        boolean eof = lines.isEmpty();

        if (!eof) {
            for (String line : lines) {
                line = line.trim();
                if (line.length() < 8) {
                    line = String.format("%-8s", line);
                }

                String inDept = line.substring(0, 2);
                BigDecimal inAmt = new BigDecimal(line.substring(2, 8)).setScale(2);

                if (!inDept.equals(wsPrev) && !wsFirst) {
                    printSub(wsPrev, wsSub);
                    wsSub = BigDecimal.ZERO;
                }
                wsFirst = false;
                wsPrev = inDept;
                wsSub = wsSub.add(inAmt);
                wsGrand = wsGrand.add(inAmt);
            }

            if (!wsFirst) {
                printSub(wsPrev, wsSub);
            }
        }

        BigDecimal outGrand = wsGrand.setScale(2);
        System.out.println("GRAND      " + outGrand);
    }

    private static void printSub(String dept, BigDecimal sub) {
        System.out.println("DEPT " + dept + " " + sub.setScale(2));
    }
}
