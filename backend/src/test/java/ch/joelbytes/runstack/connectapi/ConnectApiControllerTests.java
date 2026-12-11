package ch.joelbytes.runstack.connectapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class ConnectApiControllerTests {
    @Test
    void triggersAnActivitySync() {
        ConnectApiService service = mock(ConnectApiService.class);
        ConnectApiSyncResultDTO result = new ConnectApiSyncResultDTO(
                2, 2, Instant.parse("2026-12-01T00:00:00Z"),
                Instant.parse("2026-12-03T00:00:00Z"));
        when(service.loadNewActivities()).thenReturn(result);

        ResponseEntity<ConnectApiSyncResultDTO> response =
                new ConnectApiController(service).loadNewActivities();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(result);
    }
}
