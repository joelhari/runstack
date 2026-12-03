package ch.joelbytes.runstack.connectapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.queryParam;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class ConnectApiClientTests {
    private MockRestServiceServer server;
    private ConnectApiClient client;

    @BeforeEach
    void setUp() {
        ConnectApiProperties properties = new ConnectApiProperties();
        properties.setApiKey("personal-key");
        RestClient.Builder builder = RestClient.builder().baseUrl("https://garmin.example");
        server = MockRestServiceServer.bindTo(builder).build();
        client = new ConnectApiClient(builder.build(), properties);
    }

    @Test
    void obtainsTheRawAccessTokenUsingThePersonalApiKey() {
        server.expect(requestTo("https://garmin.example/personalapitoken-service/personal-api/personal-api-key/token"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "ApiKey personal-key"))
                .andRespond(withSuccess("bearer-token\n", MediaType.TEXT_PLAIN));

        assertThat(client.obtainAccessToken()).isEqualTo("bearer-token");
        server.verify();
    }

    @Test
    void searchesAnActivityPageWithTheDateRange() {
        server.expect(requestTo(org.hamcrest.Matchers.startsWith(
                        "https://garmin.example/activitylist-service/activities/search/activities")))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer token"))
                .andExpect(queryParam("startDate", "2026-12-01"))
                .andExpect(queryParam("endDate", "2026-12-03"))
                .andExpect(queryParam("start", "20"))
                .andExpect(queryParam("limit", "20"))
                .andRespond(withSuccess("[{\"activityId\":42}]", MediaType.APPLICATION_JSON));

        List<SummarizedActivityDTO> result = client.searchActivities(
                "token", LocalDate.parse("2026-12-01"), LocalDate.parse("2026-12-03"), 20, 20);

        assertThat(result).extracting(SummarizedActivityDTO::activityId).containsExactly(42L);
        server.verify();
    }

    @Test
    void downloadsAnActivityArchive() {
        byte[] archive = { 1, 2, 3 };
        server.expect(requestTo("https://garmin.example/download-service/files/activity/42"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer token"))
                .andRespond(withSuccess(archive, MediaType.parseMediaType("application/x-zip-compressed")));

        assertThat(client.downloadActivity("token", 42L)).isEqualTo(archive);
        server.verify();
    }
}
