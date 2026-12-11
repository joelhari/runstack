package ch.joelbytes.runstack.activity;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ActivityRepository extends JpaRepository<Activity, Long> {
    Optional<Activity> findByFitFileHash(String fitFileHash);

    @Query(value = """
            WITH buckets AS (
                SELECT
                    bucket_start,
                    bucket_start + CAST(:bucketDuration AS interval) AS bucket_end
                FROM generate_series(
                    date_trunc(:bucketUnit, CAST(:from AS timestamptz), 'UTC'),
                    CAST(:to AS timestamptz) - interval '1 microsecond',
                    CAST(:bucketDuration AS interval)
                ) AS bucket_start
            )
            SELECT
                GREATEST(bucket_start, CAST(:from AS timestamptz)) AS "bucketFrom",
                LEAST(bucket_end, CAST(:to AS timestamptz)) AS "bucketTo",
                COALESCE(SUM(activity.distance), 0)::double precision AS "distance",
                COALESCE(EXTRACT(EPOCH FROM SUM(activity.duration)), 0)::double precision
                    AS "durationSeconds",
                COUNT(activity.id) AS "activityCount"
            FROM buckets
            LEFT JOIN activity
                ON activity.date >= GREATEST(bucket_start, CAST(:from AS timestamptz))
                AND activity.date < LEAST(bucket_end, CAST(:to AS timestamptz))
            GROUP BY bucket_start, bucket_end
            ORDER BY bucket_start
            """, nativeQuery = true)
    List<ActivitySummaryProjection> summarizeByInterval(
            @Param("from") Instant from,
            @Param("to") Instant to,
            @Param("bucketUnit") String bucketUnit,
            @Param("bucketDuration") String bucketDuration);
}
