import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class WriteFR {
    public static void main(String[] args) {
        String inFilePath = "INFILE";
        String outFilePath = "OUTFILE";
        int count = 0;

        try (BufferedReader in = new BufferedReader(new FileReader(inFilePath));
             BufferedWriter out = new BufferedWriter(new FileWriter(outFilePath))) {

            String line;
            while ((line = in.readLine()) != null) {
                String[] parts = line.split("\\s+");
                String id = parts[0];
                int qty = Integer.parseInt(parts[1]);
                BigDecimal price = new BigDecimal(parts[2]);
                BigDecimal value = BigDecimal.valueOf(qty).multiply(price).setScale(2, RoundingMode.HALF_UP);

                String formattedLine = String.format("%-4s%02d%7.2f", id, qty, value.doubleValue());
                out.write(formattedLine);
                out.newLine();
                count++;
            }

            System.out.println("WRITTEN " + count);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
