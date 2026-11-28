This COBOL program generates a sales report with a control break on the region. It reads sales records from a file named "SALESFILE" and writes the report to a file named "REPORT". The program accepts a minimum sales amount from standard input, excluding sales below that threshold.

The program processes each sales record, checking if the region is valid and if the sale amount meets the minimum threshold. If the region changes or it's the first record, a region break is performed, writing the previous region's subtotal to the report. The program keeps track of the number of skipped sales and total breaks.

For each valid sale, the program updates the current region's subtotal and grand total. When a region break occurs or at the end of the file, the program writes the region's subtotal and resets the counters.

Finally, the program prints the total number of regions and skipped sales, then closes the files and terminates. The report includes region labels, counts, and subtotals, followed by a grand total line.