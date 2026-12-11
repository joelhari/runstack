package ch.joelbytes.runstack.connectapi;

import java.time.Instant;

public record ConnectApiSyncResultDTO(
        int activitiesFound,
        int activitiesImported,
        Instant previousSyncAt,
        Instant syncedAt
) {
}
