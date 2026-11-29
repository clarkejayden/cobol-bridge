import java.io.*;
import java.text.DecimalFormat;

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
                double price = Double.parseDouble(parts[2]);
                double value = qty * price;

                String formattedLine = String.format("%-4s%02d%7.2f", id, qty, value);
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
