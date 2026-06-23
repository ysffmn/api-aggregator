package api_aggregator.io;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import api_aggregator.ApiDataStorage;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class JsonDataWriter {

    private static final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .enable(SerializationFeature.INDENT_OUTPUT);

    public static void saveDataToFile(List<ApiDataStorage> data, String filename, boolean isAppend) {
        if (data.isEmpty()) {
            return;
        }
        File file = new File(filename);
        try {
            List<ApiDataStorage> allData = new ArrayList<>(data);
            if (isAppend && file.exists() && file.length() > 0) {
                List<ApiDataStorage> existing = mapper.readValue(file, new TypeReference<>() {});
                allData.addAll(0, existing);
            }
            mapper.writerWithDefaultPrettyPrinter().writeValue(file, allData);
        } catch (IOException e) {
            System.err.println("ERROR: cannot write data to JSON file: " + filename);
        }
    }
}
