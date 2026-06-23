package api_aggregator.io;

import com.fasterxml.jackson.databind.JsonNode;
import com.opencsv.CSVWriter;
import api_aggregator.ApiDataStorage;

import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class CsvDataWriter {

    public static void saveDataToFile(List<ApiDataStorage> data, String filename, boolean isAppend) {
        if (data.isEmpty()) {
            return;
        }

        Set<String> allPaths = new LinkedHashSet<>();
        List<Map<String, String>> rowsData = new ArrayList<>();

        for (ApiDataStorage unit : data) {
            String source = unit.source();
            JsonNode dataNode = unit.data();
            Map<String, String> flat = flattenJson("", dataNode);

            Map<String, String> prefixed = new LinkedHashMap<>();
            for (Map.Entry<String, String> field : flat.entrySet()) {
                String key = source + "_" + field.getKey();
                prefixed.put(key, field.getValue());
                allPaths.add(key);
            }
            rowsData.add(prefixed);
        }

        List<String> header = new ArrayList<>();
        header.add("id");
        header.add("source");
        header.add("timestamp");
        header.addAll(allPaths);

        try (CSVWriter writer = new CSVWriter(new FileWriter(filename, isAppend))) {
            if (!isAppend) {
                writer.writeNext(header.toArray(new String[0]));
            }
            for (int i = 0; i < data.size(); i++) {
                ApiDataStorage unit = data.get(i);
                Map<String, String> rowMap = rowsData.get(i);

                List<String> row = new ArrayList<>();
                row.add(unit.id());
                row.add(unit.source());
                row.add(unit.timestamp().toString());

                for (String path : allPaths) {
                    row.add(rowMap.getOrDefault(path, ""));
                }
                writer.writeNext(row.toArray(new String[0]));
            }
        } catch (IOException e) {
            System.err.println("ERROR: cannot write data to CSV file: " + filename);
        }
    }

    private static Map<String, String> flattenJson(String prefix, JsonNode node) {
        Map<String, String> result = new LinkedHashMap<>();
        if (node.isObject()) {
            node.fields().forEachRemaining(entry -> {
                String newPrefix = prefix.isEmpty() ? entry.getKey() : prefix + "." + entry.getKey();
                result.putAll(flattenJson(newPrefix, entry.getValue()));
            });
        } else if (node.isArray()) {
            result.put(prefix, node.toString());
        } else if (node.isValueNode()) {
            result.put(prefix, node.asText());
        } else if (node.isNull()) {
            result.put(prefix, "");
        }
        return result;
    }
}
