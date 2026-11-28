import java.io.*;
import java.nio.file.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Main {
    public static void main(String[] args) throws Exception {
        // File handling
        Path empFile = Path.of("EMPFILE");
        Path payFile = Path.of("PAYFILE");

        // Input file handling
        try (BufferedReader in = new BufferedReader(new FileReader(empFile))) {
            // Output file handling
            try (BufferedWriter out = new BufferedWriter(new FileWriter(payFile))) {
                // Working storage
                String wsEOF = "N";
                int wsRead = 0;
                int wsPaid = 0;
                int wsSkipped = 0;
                BigDecimal wsOTHours = BigDecimal.ZERO;
                BigDecimal wsGross = BigDecimal.ZERO;
                BigDecimal wsTotal = BigDecimal.ZERO;
                String outCount = "0";
                BigDecimal outTotal = BigDecimal.ZERO;

                // Copybook EMPREC
                String[] empRecOffsets = {"0-5", "5-20", "20-23", "23-28", "28-32", "32-33"};
                String[] empRecNames = {"EMP-ID", "EMP-NAME", "EMP-DEPT", "EMP-RATE", "EMP-HOURS", "EMP-STATUS"};

                // Read and process each record
                String line;
                while ((line = in.readLine()) != null) {
                    wsEOF = "Y";
                    wsRead++;

                    // Pad line to record length (33)
                    String paddedLine = line;
                    while (paddedLine.length() < 33) paddedLine += " ";

                    // Extract fields
                    for (int i = 0; i < empRecOffsets.length; i++) {
                        String offset = empRecOffsets[i];
                        String name = empRecNames[i];
                        BigDecimal value = new BigDecimal(paddedLine.substring(offset));
                        switch (name) {
                            case "EMP-ID":
                                // No action needed for ID
                                break;
                            case "EMP-NAME":
                                // No action needed for name
                                break;
                            case "EMP-DEPT":
                                // No action needed for department
                                break;
                            case "EMP-RATE":
                                // No action needed for rate
                                break;
                            case "EMP-HOURS":
                                // No action needed for hours
                                break;
                            case "EMP-STATUS":
                                // No action needed for status
                                break;
                        }
                    }

                    // Check if employee is active and has a known department
                    if (!wsEOF.equals("Y") && wsRead > 0) {
                        if (!"A".equals(empRecNames[5])) {
                            wsSkipped++;
                            continue;
                        }

                        // Calculate gross pay, including overtime
                        BigDecimal hours = new BigDecimal(paddedLine.substring(28, 32));
                        if (hours.compareTo(BigDecimal.valueOf(40)) > 0) {
                            wsOTHours = hours.subtract(BigDecimal.valueOf(40));
                            wsGross = empRate.multiply(BigDecimal.valueOf(40)).add(empRate.multiply(BigDecimal.valueOf(1.5)).multiply(wsOTHours));
                            wsOTHours = wsOTHours.setScale(0, RoundingMode.HALF_UP);
                            wsGross = wsGross.setScale(0, RoundingMode.HALF_UP);
                        } else {
                            wsGross = empRate.multiply(hours);
                        }

                        wsPaid++;
                        wsTotal = wsTotal.add(wsGross);

                        // Prepare output record
                        String id = paddedLine.substring(0, 5);
                        String name = paddedLine.substring(5, 20);
                        String dept = paddedLine.substring(20, 23);
                        String gross = wsGross.toString();
                        String flag = "OVERTIME";
                        String rec = id + " " + name + " " + dept + " " + gross + " " + flag;
                        out.write(rec + "\n");
                        out.flush();
                    }
                }

                // Display results
                out.write(wsRead + " RECORDS READ\n");
                out.write(wsPaid + " PAID\n");
                out.write(wsSkipped + " SKIPPED\n");
                out.write(wsTotal + " TOTAL GROSS\n");

                // Flush and close output file
                out.close();

                // Display results
                System.out.println(wsRead + " RECORDS READ");
                System.out.println(wsPaid + " PAID");
                System.out.println(wsSkipped + " SKIPPED");
                System.out.println(wsTotal + " TOTAL GROSS");
            }
        } catch (IOException e) {
            throw new Exception(e);
        }
    }
}
