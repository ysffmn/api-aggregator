package api_aggregator;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class ResponseParser {

    private static final ObjectMapper mapper = new ObjectMapper();

    public static ApiDataStorage parseResponseToObject(String source, String response) {
        try {
            if (response != null) {
                JsonNode jsonData = mapper.readTree(response);
                return new ApiDataStorage(source, jsonData);
            }
            System.err.println("Got null response from source: " + source);
            return null;
        } catch (JsonProcessingException e) {
            System.err.println("ERROR: JSON parsing failed for source: " + source);
            return null;
        }
    }
}
