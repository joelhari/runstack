package ch.joelbytes.runstack.activity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Test;

class ActivityRecordPaceCalculatorTests {

    private static final Instant START = Instant.parse("2026-11-24T10:00:00Z");

    @Test
    void calculatesTimePaceUsingDefaultThirtySecondWindow() {
        Activity activity = activityWithRecords(0, 50, 100, 150, 200);

        ActivityRecordPaceCalculator.calculateTimePaces(activity);

        assertThat(activity.getRecords()).extracting(ActivityRecord::getPaceT)
                .containsExactly(Duration.ofMinutes(5), Duration.ofMinutes(5),
                        Duration.ofMinutes(5), Duration.ofMinutes(5), Duration.ofMinutes(5));
    }

    @Test
    void calculatesTimePaceWithInterpolationAndCustomWindow() {
        Activity activity = activityWithRecords(0, 50, 100, 150, 200);

        ActivityRecordPaceCalculator.calculateTimePaces(activity, Duration.ofSeconds(20));

        assertThat(activity.getRecords().get(2).getPaceT()).isEqualTo(Duration.ofMinutes(5));
    }

    @Test
    void calculatesDistancePaceUsingDefaultHundredMetreWindow() {
        Activity activity = activityWithRecords(0, 50, 100, 150, 200);

        ActivityRecordPaceCalculator.calculateDistancePaces(activity);

        assertThat(activity.getRecords()).extracting(ActivityRecord::getPaceD)
                .containsExactly(Duration.ofMinutes(5), Duration.ofMinutes(5),
                        Duration.ofMinutes(5), Duration.ofMinutes(5), Duration.ofMinutes(5));
    }

    @Test
    void usesTheActualShortenedTimeWindowAtTheBoundaries() {
        Activity activity = activityWithRecords(0, 30, 100);

        ActivityRecordPaceCalculator.calculateTimePaces(activity);

        assertThat(activity.getRecords().getFirst().getPaceT())
                .isEqualTo(Duration.ofMinutes(8).plusSeconds(20));
        assertThat(activity.getRecords().getLast().getPaceT().toMillis())
                .isCloseTo(214_286L, within(1L));
    }

    @Test
    void usesTheActualShortenedDistanceWindowAtTheBoundaries() {
        Activity activity = activityWithRecords(0, 30, 100);

        ActivityRecordPaceCalculator.calculateDistancePaces(activity);

        assertThat(activity.getRecords().getFirst().getPaceD().toMillis())
                .isCloseTo(385_714L, within(1L));
        assertThat(activity.getRecords().getLast().getPaceD().toMillis())
                .isCloseTo(214_286L, within(1L));
    }

    @Test
    void calculatesDistancePaceWithInterpolationAndCustomWindow() {
        Activity activity = activityWithRecords(0, 50, 100, 150, 200);

        ActivityRecordPaceCalculator.calculateDistancePaces(activity, 80);

        assertThat(activity.getRecords().get(2).getPaceD()).isEqualTo(Duration.ofMinutes(5));
    }

    @Test
    void leavesPaceEmptyWhenNoDistanceWasCovered() {
        Activity activity = activityWithRecords(0, 0, 0, 0, 0);

        ActivityRecordPaceCalculator.calculatePaces(activity);

        assertThat(activity.getRecords()).allSatisfy(record -> {
            assertThat(record.getPaceT()).isNull();
            assertThat(record.getPaceD()).isNull();
        });
    }

    @Test
    void rejectsInvalidWindows() {
        Activity activity = new Activity();

        assertThatThrownBy(() -> ActivityRecordPaceCalculator.calculateTimePaces(
                activity, Duration.ZERO))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> ActivityRecordPaceCalculator.calculateDistancePaces(activity, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private Activity activityWithRecords(float... distances) {
        Activity activity = new Activity();
        for (int index = 0; index < distances.length; index++) {
            ActivityRecord record = new ActivityRecord();
            record.setRecordedAt(START.plusSeconds(index * 15L));
            record.setDistance(distances[index]);
            activity.addRecord(record);
        }
        return activity;
    }
}
