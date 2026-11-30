import java.io.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.util.*;

public class Main {

    public static void main(String[] args) throws Exception {
        Path inFile = Path.of("INFILE");
        Path outFile = Path.of("OUTFILE");

        // File handling
        Files.deleteIfExists(outFile);
        Files.createFile(inFile);

        // Working storage
        String wsEOF = "N";
        String wsFirst = "Y";
        String wsPrev = "   ";
        BigDecimal wsSub = BigDecimal.ZERO;
        BigDecimal wsGrand = BigDecimal.ZERO;
        BigDecimal outSub = BigDecimal.ZERO;
        BigDecimal outGrand = BigDecimal.ZERO;

        // Process input file
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(inFile.toFile())))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String dept = line.substring(0, 2);
                BigDecimal amt = new BigDecimal(line.substring(2));

                if (wsFirst.equals("Y") || !dept.equals(wsPrev)) {
                    outSub = wsSub;
                    System.out.println("DEPT " + wsPrev + " " + outSub);
                    wsSub = BigDecimal.ZERO;
                }

                wsFirst = "N";
                wsPrev = dept;
                wsSub = wsSub.add(amt);
                wsGrand = wsGrand.add(amt);
            }
        }

        // First record handling
        if (!wsFirst.equals("Y")) {
            outSub = wsSub;
            System.out.println("DEPT " + wsPrev + " " + outSub);
            wsSub = BigDecimal.ZERO;
        }

        // Grand total
        outGrand = wsGrand;
        System.out.println("GRAND      " + outGrand);

        // Write output file
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outFile.toFile()))) {
            writer.write(outGrand.toString());
            writer.newLine();
        }
    }
}
