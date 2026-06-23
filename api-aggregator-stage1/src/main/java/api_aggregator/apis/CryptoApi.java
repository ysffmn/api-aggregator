package api_aggregator.apis;

import org.apache.hc.client5.http.classic.methods.HttpGet;

public class CryptoApi implements ApiClient {
    @Override
    public String getSourceName() {
        return "cryptoApi";
    }

    @Override
    public String buildUrl() {
        return "https://api.coingecko.com/api/v3/coins/markets"
                + "?vs_currency=usd"
                + "&ids=bitcoin,ethereum,solana,toncoin"
                + "&order=market_cap_desc"
                + "&sparkline=false"
                + "&price_change_percentage=24h";
    }

    @Override
    public String getStringResponse() {
        HttpGet request = new HttpGet(buildUrl());
        request.setHeader("User-Agent", "Mozilla/5.0");
        return RequestSender.sendRequest(request);
    }
}