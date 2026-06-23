package api_aggregator.io;

import api_aggregator.ApiDataStorage;
import api_aggregator.apis.ApiRegistry;
import java.util.List;

public class FileIO {
    public static synchronized void writeData(List<ApiDataStorage> data, String extension, boolean append) {
        String filename = "result." + extension.toLowerCase();
        switch (extension.toLowerCase()) {
            case "json" -> JsonDataWriter.saveDataToFile(data, filename, append);
            case "csv"  -> CsvDataWriter.saveDataToFile(data, filename, append);
            default     -> System.err.println("Unsupported file format: " + extension);
        }
    }

    public static void printData(String extension, String sourceFilter) {
        String filename = "result." + extension.toLowerCase();
        switch (extension.toLowerCase()) {
            case "json" -> JsonFilePrinter.printFile(filename, sourceFilter);
            case "csv"  -> CsvFilePrinter.printFile(filename, sourceFilter);
            default     -> System.err.println("Unsupported file format: " + extension);
        }
    }

    public static String resolveSourceFilter(String input) {
        if (input == null) return null;
        String trimmed = input.trim();
        if (trimmed.equalsIgnoreCase("A") || trimmed.equalsIgnoreCase("all") || trimmed.isEmpty()) {
            return "";
        }
        try {
            int index = Integer.parseInt(trimmed) - 1;
            List<String> keys = List.copyOf(ApiRegistry.getAll().keySet());
            if (index >= 0 && index < keys.size()) {
                return keys.get(index);
            }
        } catch (NumberFormatException ignored) {}
        if (ApiRegistry.contains(trimmed)) {
            return trimmed;
        }
        return null;
    }
}