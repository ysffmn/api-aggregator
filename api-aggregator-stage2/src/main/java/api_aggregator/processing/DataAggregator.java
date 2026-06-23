package api_aggregator.processing;

import api_aggregator.ApiDataStorage;
import api_aggregator.apis.ApiRegistry;
import api_aggregator.ResponseParser;
import api_aggregator.apis.ApiClient;
import java.util.ArrayList;
import java.util.List;

public class DataAggregator {
    public static List<ApiDataStorage> fetchData(List<String> sourceNames) {
        List<ApiDataStorage> result = new ArrayList<>();
        for (String name : sourceNames) {
            ApiClient client = ApiRegistry.getByName(name);
            if (client == null) {
                System.err.println("Unknown API source: " + name);
                continue;
            }
            System.out.println("Fetching data from: " + name + " ...");
            String response = client.getStringResponse();
            ApiDataStorage record = ResponseParser.parseResponseToObject(name, response);
            if (record != null) {
                result.add(record);
                System.out.println("  OK: received " + name);
            } else {
                System.err.println("  FAIL: could not parse response from " + name);
            }
        }
        return result;
    }
}
