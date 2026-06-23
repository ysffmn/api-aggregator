package api_aggregator.apis;

import org.apache.hc.client5.http.classic.methods.HttpGet;
import java.io.InputStream;
import java.util.Properties;

public class NewsApi implements ApiClient {

    private static final String API_KEY;

    static {
        String key = null;
        try (InputStream input = NewsApi.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            Properties prop = new Properties();
            prop.load(input);
            key = prop.getProperty("news.api.key");
            if (key == null || key.trim().isEmpty()) {
                System.err.println("Warning: news.api.key not found in config.properties");
            }
        } catch (Exception e) {
            System.err.println("Failed to load config.properties: " + e.getMessage());
        }
        API_KEY = key;
    }

    @Override
    public String getSourceName() {
        return "newsApi";
    }

    @Override
    public String buildUrl() {
        return "https://newsdata.io/api/1/latest"
                + "?apikey=" + API_KEY
                + "&country=us"
                + "&language=en"
                + "&category=technology"
                + "&size=5";
    }

    @Override
    public String getStringResponse() {
        HttpGet request = new HttpGet(buildUrl());
        return RequestSender.sendRequest(request);
    }
}
