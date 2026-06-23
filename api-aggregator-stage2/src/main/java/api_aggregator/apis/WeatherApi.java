package api_aggregator.apis;

import org.apache.hc.client5.http.classic.methods.HttpGet;

public class WeatherApi implements ApiClient {

    @Override
    public String getSourceName() {
        return "weatherApi";
    }

    @Override
    public String buildUrl() {
        return "https://api.open-meteo.com/v1/forecast"
                + "?latitude=59.9311&longitude=30.3609"
                + "&hourly=temperature_2m,precipitation,pressure_msl,cloud_cover,wind_speed_10m"
                + "&timezone=Europe%2FMoscow"
                + "&forecast_days=1";
    }

    @Override
    public String getStringResponse() {
        HttpGet request = new HttpGet(buildUrl());
        return RequestSender.sendRequest(request);
    }
}
