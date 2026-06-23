package api_aggregator.io;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class CsvFilePrinter {

    public static void printFile(String filename, String sourceFilter) {
        File file = new File(filename);
        if (!file.exists()) {
            System.err.println("File not found: " + filename);
            return;
        }
        try (CSVReader reader = new CSVReader(new FileReader(filename))) {
            List<String[]> allLines = reader.readAll();
            if (allLines.isEmpty()) {
                System.out.println("File is empty.");
                return;
            }

            String[] header = allLines.get(0);
            int sourceIndex = -1;
            for (int i = 0; i < header.length; i++) {
                if ("source".equalsIgnoreCase(header[i])) {
                    sourceIndex = i;
                    break;
                }
            }

            System.out.println(Arrays.toString(header));
            final int si = sourceIndex;
            for (int i = 1; i < allLines.size(); i++) {
                String[] row = allLines.get(i);
                if (sourceFilter == null || sourceFilter.isEmpty()
                        || (si >= 0 && row[si].equalsIgnoreCase(sourceFilter))) {
                    System.out.println(Arrays.toString(row));
                }
            }
        } catch (IOException | CsvException e) {
            System.err.println("Cannot read CSV file: " + filename);
        }
    }
}
