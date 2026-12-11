package ch.joelbytes.runstack.activity;

import java.time.Duration;
import java.time.Instant;

public record ActivitySummaryDTO(
        Instant from,
        Instant to,
        double distance,
        Duration duration,
        long activityCount
) {
}
