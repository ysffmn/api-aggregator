package api_aggregator.apis;

import java.util.LinkedHashMap;
import java.util.Map;

public class ApiRegistry {
    private static final Map<String, ApiClient> REGISTRY = new LinkedHashMap<>();

    static {
        WeatherApi weather = new WeatherApi();
        CryptoApi crypto = new CryptoApi();
        NewsApi news = new NewsApi();
        REGISTRY.put(weather.getSourceName(), weather);
        REGISTRY.put(crypto.getSourceName(), crypto);
        REGISTRY.put(news.getSourceName(), news);
    }

    public static Map<String, ApiClient> getAll() {
        return REGISTRY;
    }

    public static ApiClient getByName(String name) {
        return REGISTRY.get(name);
    }

    public static boolean contains(String name) {
        return REGISTRY.containsKey(name);
    }
}
