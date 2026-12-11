package ch.joelbytes.runstack.connectapi;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class ConnectApiClient {
    private static final String TOKEN_PATH =
            "/personalapitoken-service/personal-api/personal-api-key/token";
    private static final String ACTIVITY_SEARCH_PATH =
            "/activitylist-service/activities/search/activities";
    private static final String ACTIVITY_DOWNLOAD_PATH =
            "/download-service/files/activity/{activityId}";
    private static final MediaType ZIP_MEDIA_TYPE =
            MediaType.parseMediaType("application/x-zip-compressed");
    private static final MediaType STANDARD_ZIP_MEDIA_TYPE =
            MediaType.parseMediaType("application/zip");

    private final RestClient restClient;
    private final ConnectApiProperties properties;

    public ConnectApiClient(
        RestClient connectApiRestClient,
        ConnectApiProperties properties
    ) {
        this.restClient = connectApiRestClient;
        this.properties = properties;
    }

    public String obtainAccessToken() {
        String apiKey = properties.getApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            throw new ConnectApiException(
                    "Garmin Connect API key is not configured in runstack.connect-api.api-key");
        }

        try {
            String token = restClient.post()
                .uri(TOKEN_PATH)
                .header(HttpHeaders.AUTHORIZATION, "ApiKey " + apiKey.trim())
                .accept(MediaType.ALL)
                .retrieve()
                .body(String.class);
            if (token == null || token.isBlank()) {
                throw new ConnectApiException("Garmin returned an empty access token");
            }
            return token.trim();
        } catch (RestClientException exception) {
            throw new ConnectApiException("Could not obtain a Garmin access token", exception);
        }
    }

    public List<SummarizedActivityDTO> searchActivities(
        String accessToken,
        LocalDate startDate,
        LocalDate endDate,
        int start,
        int limit
    ) {
        try {
            SummarizedActivityDTO[] activities = restClient.get()
                .uri(uriBuilder -> uriBuilder
                    .path(ACTIVITY_SEARCH_PATH)
                    .queryParam("startDate", startDate)
                    .queryParam("endDate", endDate)
                    .queryParam("start", start)
                    .queryParam("limit", limit)
                    .queryParam("activityType", "running")
                    .build())
                .headers(headers -> headers.setBearerAuth(accessToken))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(SummarizedActivityDTO[].class);
            return activities == null ? List.of() : Arrays.asList(activities);
        } catch (RestClientException exception) {
            throw new ConnectApiException("Could not search Garmin activities", exception);
        }
    }

    public byte[] downloadActivity(String accessToken, long activityId) {
        try {
            byte[] archive = restClient.get()
                .uri(ACTIVITY_DOWNLOAD_PATH, activityId)
                .headers(headers -> headers.setBearerAuth(accessToken))
                .accept(STANDARD_ZIP_MEDIA_TYPE, ZIP_MEDIA_TYPE, MediaType.APPLICATION_OCTET_STREAM)
                .retrieve()
                .body(byte[].class);
            if (archive == null || archive.length == 0) {
                throw new ConnectApiException(
                        "Garmin returned an empty archive for activity " + activityId);
            }
            return archive;
        } catch (RestClientException exception) {
            throw new ConnectApiException(
                    "Could not download Garmin activity " + activityId, exception);
        }
    }
}
