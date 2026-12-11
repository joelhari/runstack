package ch.joelbytes.runstack.activity;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;

final class ActivityRecordPaceCalculator {

    static final Duration DEFAULT_TIME_WINDOW = Duration.ofSeconds(30);
    static final double DEFAULT_DISTANCE_WINDOW_METRES = 100D;

    private ActivityRecordPaceCalculator() {
    }

    static void calculatePaces(Activity activity) {
        calculateTimePaces(activity, DEFAULT_TIME_WINDOW);
        calculateDistancePaces(activity, DEFAULT_DISTANCE_WINDOW_METRES);
    }

    static void calculateTimePaces(Activity activity) {
        calculateTimePaces(activity, DEFAULT_TIME_WINDOW);
    }

    static void calculateTimePaces(Activity activity, Duration window) {
        if (window == null || window.isZero() || window.isNegative()) {
            throw new IllegalArgumentException("time window must be positive");
        }

        List<ActivityRecord> records = recordsByTime(activity);
        activity.getRecords().forEach(record -> record.setPaceT(null));
        if (records.size() < 2) {
            return;
        }

        Duration before = window.dividedBy(2);
        Duration after = window.minus(before);
        Instant firstTime = records.getFirst().getRecordedAt();
        Instant lastTime = records.getLast().getRecordedAt();

        for (ActivityRecord record : records) {
            Instant from = latest(record.getRecordedAt().minus(before), firstTime);
            Instant to = earliest(record.getRecordedAt().plus(after), lastTime);

            Double fromDistance = distanceAt(records, from);
            Double toDistance = distanceAt(records, to);
            if (fromDistance == null || toDistance == null) {
                continue;
            }
            record.setPaceT(pace(
                    Duration.between(from, to).toNanos(), toDistance - fromDistance));
        }
    }

    static void calculateDistancePaces(Activity activity) {
        calculateDistancePaces(activity, DEFAULT_DISTANCE_WINDOW_METRES);
    }

    static void calculateDistancePaces(Activity activity, double windowMetres) {
        if (!Double.isFinite(windowMetres) || windowMetres <= 0) {
            throw new IllegalArgumentException("distance window must be positive");
        }

        List<ActivityRecord> records = recordsByDistance(activity);
        activity.getRecords().forEach(record -> record.setPaceD(null));
        if (records.size() < 2) {
            return;
        }

        double before = windowMetres / 2D;
        double after = windowMetres - before;
        double firstDistance = records.getFirst().getDistance();
        double lastDistance = records.getLast().getDistance();

        for (ActivityRecord record : records) {
            double from = Math.max(record.getDistance() - before, firstDistance);
            double to = Math.min(record.getDistance() + after, lastDistance);

            Instant fromTime = timeAt(records, from);
            Instant toTime = timeAt(records, to);
            if (fromTime == null || toTime == null || !toTime.isAfter(fromTime)) {
                continue;
            }
            record.setPaceD(pace(Duration.between(fromTime, toTime).toNanos(), to - from));
        }
    }

    private static Instant latest(Instant first, Instant second) {
        return first.isAfter(second) ? first : second;
    }

    private static Instant earliest(Instant first, Instant second) {
        return first.isBefore(second) ? first : second;
    }

    private static List<ActivityRecord> recordsByTime(Activity activity) {
        return activity.getRecords().stream()
                .filter(record -> record.getRecordedAt() != null)
                .filter(record -> validDistance(record.getDistance()))
                .sorted(Comparator.comparing(ActivityRecord::getRecordedAt))
                .toList();
    }

    private static List<ActivityRecord> recordsByDistance(Activity activity) {
        return activity.getRecords().stream()
                .filter(record -> record.getRecordedAt() != null)
                .filter(record -> validDistance(record.getDistance()))
                .sorted(Comparator.comparing(ActivityRecord::getDistance)
                        .thenComparing(ActivityRecord::getRecordedAt))
                .toList();
    }

    private static boolean validDistance(Float distance) {
        return distance != null && Float.isFinite(distance);
    }

    private static Double distanceAt(List<ActivityRecord> records, Instant target) {
        for (int index = 0; index < records.size(); index++) {
            ActivityRecord upper = records.get(index);
            int comparison = upper.getRecordedAt().compareTo(target);
            if (comparison == 0) {
                return upper.getDistance().doubleValue();
            }
            if (comparison > 0) {
                if (index == 0) {
                    return null;
                }
                ActivityRecord lower = records.get(index - 1);
                long intervalNanos = Duration.between(
                        lower.getRecordedAt(), upper.getRecordedAt()).toNanos();
                if (intervalNanos <= 0) {
                    return null;
                }
                double fraction = (double) Duration.between(
                        lower.getRecordedAt(), target).toNanos() / intervalNanos;
                return lower.getDistance()
                        + fraction * (upper.getDistance() - lower.getDistance());
            }
        }
        return null;
    }

    private static Instant timeAt(List<ActivityRecord> records, double targetDistance) {
        for (int index = 0; index < records.size(); index++) {
            ActivityRecord upper = records.get(index);
            int comparison = Double.compare(upper.getDistance(), targetDistance);
            if (comparison == 0) {
                return upper.getRecordedAt();
            }
            if (comparison > 0) {
                if (index == 0) {
                    return null;
                }
                ActivityRecord lower = records.get(index - 1);
                double intervalDistance = upper.getDistance() - lower.getDistance();
                if (intervalDistance <= 0) {
                    return null;
                }
                double fraction = (targetDistance - lower.getDistance()) / intervalDistance;
                long intervalNanos = Duration.between(
                        lower.getRecordedAt(), upper.getRecordedAt()).toNanos();
                return lower.getRecordedAt().plusNanos(Math.round(fraction * intervalNanos));
            }
        }
        return null;
    }

    private static Duration pace(long elapsedNanos, double distanceMetres) {
        if (elapsedNanos <= 0 || !Double.isFinite(distanceMetres) || distanceMetres <= 0) {
            return null;
        }
        return Duration.ofNanos(Math.round(elapsedNanos * 1_000D / distanceMetres));
    }
}
