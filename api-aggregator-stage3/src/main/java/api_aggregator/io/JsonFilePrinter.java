package api_aggregator.io;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import api_aggregator.ApiDataStorage;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class JsonFilePrinter {

    private static final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .enable(SerializationFeature.INDENT_OUTPUT);

    public static void printFile(String filename, String sourceFilter) {
        File file = new File(filename);
        if (!file.exists()) {
            System.err.println("File not found: " + filename);
            return;
        }
        try {
            List<ApiDataStorage> allData = mapper.readValue(file, new TypeReference<>() {});
            if (sourceFilter != null && !sourceFilter.isEmpty()) {
                allData = allData.stream()
                        .filter(r -> r.source().equalsIgnoreCase(sourceFilter))
                        .toList();
            }
            if (allData.isEmpty()) {
                System.out.println("No records found" + (sourceFilter != null && !sourceFilter.isEmpty() ? " for source: " + sourceFilter : "") + ".");
                return;
            }
            for (ApiDataStorage record : allData) {
                System.out.println("ID:        " + record.id());
                System.out.println("Source:    " + record.source());
                System.out.println("Timestamp: " + record.timestamp());
                System.out.println("Data:");
                System.out.println(mapper.writerWithDefaultPrettyPrinter().writeValueAsString(record.data()));
                System.out.println("---");
            }
        } catch (IOException e) {
            System.err.println("Cannot read JSON file: " + filename);
        }
    }
}
