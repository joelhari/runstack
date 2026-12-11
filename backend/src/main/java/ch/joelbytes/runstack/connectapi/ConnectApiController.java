package ch.joelbytes.runstack.connectapi;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/v1/connect-api")
public class ConnectApiController {
    private final ConnectApiService connectApiService;

    public ConnectApiController(
        ConnectApiService connectApiService
    ) {
        this.connectApiService = connectApiService;
    }

    @PostMapping("/activities/sync")
    public ResponseEntity<ConnectApiSyncResultDTO> loadNewActivities() {
        return ResponseEntity.ok(connectApiService.loadNewActivities());
    }
}
