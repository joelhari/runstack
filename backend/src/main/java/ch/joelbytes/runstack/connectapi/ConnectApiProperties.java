package ch.joelbytes.runstack.connectapi;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "runstack.connect-api")
public class ConnectApiProperties {
    private String baseUrl = "https://personal.connectapi.garmin.com";
    private String apiKey = "";

    public String getBaseUrl() {
        return baseUrl;
    }
    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }
    public String getApiKey() {
        return apiKey;
    }
    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }
}
