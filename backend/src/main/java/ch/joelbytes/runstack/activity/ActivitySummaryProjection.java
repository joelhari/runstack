package ch.joelbytes.runstack.activity;

import java.time.Instant;

public interface ActivitySummaryProjection {
    Instant getBucketFrom();
    Instant getBucketTo();
    Double getDistance();
    Double getDurationSeconds();
    Long getActivityCount();
}
