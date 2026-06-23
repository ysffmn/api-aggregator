package api_aggregator.processing;

import api_aggregator.ApiDataStorage;
import api_aggregator.apis.ApiRegistry;
import java.util.ArrayList;
import java.util.List;

public class GeneralProcessor {
    public static String[] parseApiPreferences(String input) {
        List<String> keys = List.copyOf(ApiRegistry.getAll().keySet());

        if (input.equalsIgnoreCase("all") || input.equalsIgnoreCase("A")) {
            return keys.toArray(new String[0]);
        }

        String[] tokens = input.split(",");
        List<String> valid = new ArrayList<>();
        for (String token : tokens) {
            String t = token.trim();
            if (t.isEmpty()) continue;
            try {
                int idx = Integer.parseInt(t) - 1;
                if (idx >= 0 && idx < keys.size()) {
                    valid.add(keys.get(idx));
                } else {
                    System.err.println("Invalid API index: " + t);
                }
            } catch (NumberFormatException e) {
                if (ApiRegistry.contains(t)) {
                    valid.add(t);
                } else {
                    System.err.println("Unknown API: " + t);
                }
            }
        }
        return valid.toArray(new String[0]);
    }

    public static List<ApiDataStorage> collectResponsesFromApis(String[] apis) {
        return DataAggregator.fetchData(List.of(apis));
    }
}
