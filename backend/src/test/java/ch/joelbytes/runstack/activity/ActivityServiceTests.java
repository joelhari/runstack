package ch.joelbytes.runstack.activity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

import java.io.InputStream;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

class ActivityServiceTests {

    @Test
    void getsPagedActivitiesFromRepository() {
        ActivityRepository repository = mock(ActivityRepository.class);
        Activity activity = new Activity();
        PageRequest pageRequest = PageRequest.of(0, 20);
        when(repository.findAll(pageRequest)).thenReturn(new PageImpl<>(List.of(activity)));
        ActivityService service = new ActivityService(repository, mock(FitActivityParser.class));

        var result = service.getAllActivities(pageRequest);

        assertThat(result.getContent()).containsExactly(activity);
        verify(repository).findAll(pageRequest);
    }

    @Test
    void summarizesActivitiesByWeekAndIncludesEmptyBuckets() {
        ActivityRepository repository = mock(ActivityRepository.class);
        Instant from = Instant.parse("2026-11-02T00:00:00Z");
        Instant to = Instant.parse("2026-11-23T00:00:00Z");
        when(repository.summarizeByInterval(from, to, "week", "1 week"))
                .thenReturn(List.of(
                        summary(from, "2026-11-09T00:00:00Z", 15_000, 4_500, 2),
                        summary("2026-11-09T00:00:00Z", "2026-11-16T00:00:00Z", 0, 0, 0),
                        summary("2026-11-16T00:00:00Z", to, 7_500, 2_400, 1)));
        ActivityService service = new ActivityService(repository, mock(FitActivityParser.class));

        List<ActivitySummaryDTO> result = service.getActivitySummaries(from, to, "week");

        assertThat(result).hasSize(3);
        assertThat(result.get(0).from()).isEqualTo(from);
        assertThat(result.get(0).to()).isEqualTo(Instant.parse("2026-11-09T00:00:00Z"));
        assertThat(result.get(0).distance()).isEqualTo(15_000);
        assertThat(result.get(0).duration()).isEqualTo(Duration.ofMinutes(75));
        assertThat(result.get(0).activityCount()).isEqualTo(2);
        assertThat(result.get(1).distance()).isZero();
        assertThat(result.get(1).duration()).isEqualTo(Duration.ZERO);
        assertThat(result.get(1).activityCount()).isZero();
        assertThat(result.get(2).distance()).isEqualTo(7_500);
    }

    @Test
    void summarizesActivitiesByMonth() {
        ActivityRepository repository = mock(ActivityRepository.class);
        Instant from = Instant.parse("2026-10-01T00:00:00Z");
        Instant to = Instant.parse("2026-12-01T00:00:00Z");
        when(repository.summarizeByInterval(from, to, "month", "1 month"))
                .thenReturn(List.of(
                        summary(from, "2026-11-01T00:00:00Z", 0, 0, 0),
                        summary("2026-11-01T00:00:00Z", to, 8_000, 2_400, 1)));
        ActivityService service = new ActivityService(repository, mock(FitActivityParser.class));

        List<ActivitySummaryDTO> result = service.getActivitySummaries(from, to, "month");

        assertThat(result).hasSize(2);
        assertThat(result.get(0).activityCount()).isZero();
        assertThat(result.get(1).from()).isEqualTo(Instant.parse("2026-11-01T00:00:00Z"));
        assertThat(result.get(1).activityCount()).isEqualTo(1);
    }

    @Test
    void rejectsInvalidSummaryParameters() {
        ActivityService service = new ActivityService(
                mock(ActivityRepository.class), mock(FitActivityParser.class));
        Instant instant = Instant.parse("2026-11-01T00:00:00Z");

        assertThatThrownBy(() -> service.getActivitySummaries(instant, instant, "week"))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        exception -> assertThat(exception.getStatusCode())
                                .isEqualTo(HttpStatus.BAD_REQUEST));
        assertThatThrownBy(() -> service.getActivitySummaries(
                instant, instant.plusSeconds(1), "year"))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        exception -> assertThat(exception.getStatusCode())
                                .isEqualTo(HttpStatus.BAD_REQUEST));
    }

    @Test
    void getsActivityByIdFromRepository() {
        ActivityRepository repository = mock(ActivityRepository.class);
        Activity activity = new Activity();
        when(repository.findById(42L)).thenReturn(Optional.of(activity));
        ActivityService service = new ActivityService(repository, mock(FitActivityParser.class));

        Activity result = service.getActivity(42L);

        assertThat(result).isSameAs(activity);
        verify(repository).findById(42L);
    }

    @Test
    void throwsNotFoundForUnknownActivity() {
        ActivityRepository repository = mock(ActivityRepository.class);
        when(repository.findById(99L)).thenReturn(Optional.empty());
        ActivityService service = new ActivityService(repository, mock(FitActivityParser.class));

        assertThatThrownBy(() -> service.getActivity(99L))
                .isInstanceOf(ActivityNotFoundException.class)
                .hasMessage("Activity with id 99 was not found");
    }

    @Test
    void getsActivityLaps() {
        ActivityRepository repository = mock(ActivityRepository.class);
        Activity activity = new Activity();
        ActivityLap lap = new ActivityLap();
        lap.setLapIndex(0);
        activity.addLap(lap);
        when(repository.findById(42L)).thenReturn(Optional.of(activity));
        ActivityService service = new ActivityService(repository, mock(FitActivityParser.class));

        List<ActivityLap> result = service.getActivityLaps(42L);

        assertThat(result).containsExactly(lap);
    }

    @Test
    void aggregatesActivityRecordsIntoEqualDistanceBuckets() {
        ActivityRepository repository = mock(ActivityRepository.class);
        Activity activity = new Activity();
        activity.addRecord(record(100, 140));
        activity.addRecord(record(200, 160));
        activity.addRecord(record(700, 180));
        activity.addRecord(record(1_100, 200));
        when(repository.findById(42L)).thenReturn(Optional.of(activity));
        ActivityService service = new ActivityService(repository, mock(FitActivityParser.class));

        AggregatedActivityRecordsDTO result = service.getActivityRecords(
                42L, "distance", 0, 1_000, 2);

        assertThat(result.axis()).isEqualTo(ActivityRecordAxis.DISTANCE);
        assertThat(result.bucketWidth()).isEqualTo(500);
        assertThat(result.sourceRecordCount()).isEqualTo(3);
        assertThat(result.points()).hasSize(2);
        assertThat(result.points().get(0).x()).isEqualTo(150);
        assertThat(result.points().get(0).sourceRecordCount()).isEqualTo(2);
        assertThat(result.points().get(0).heartRate()).isEqualTo(
                new AggregatedValueDTO(150D, 140D, 160D, 2));
        assertThat(result.points().get(1).heartRate()).isEqualTo(
                new AggregatedValueDTO(180D, 180D, 180D, 1));
    }

    @Test
    void aggregatesActivityRecordsByElapsedTimeAndIncludesTheRangeEnd() {
        ActivityRepository repository = mock(ActivityRepository.class);
        Activity activity = new Activity();
        activity.setDate(Instant.parse("2026-11-20T10:00:00Z"));
        ActivityRecord first = record(0, 140);
        first.setRecordedAt(Instant.parse("2026-11-20T10:00:00.500Z"));
        ActivityRecord last = record(0, 160);
        last.setRecordedAt(Instant.parse("2026-11-20T10:00:02Z"));
        activity.addRecord(first);
        activity.addRecord(last);
        when(repository.findById(42L)).thenReturn(Optional.of(activity));
        ActivityService service = new ActivityService(repository, mock(FitActivityParser.class));

        AggregatedActivityRecordsDTO result = service.getActivityRecords(
                42L, "time", 0, 2_000, 2);

        assertThat(result.sourceRecordCount()).isEqualTo(2);
        assertThat(result.points()).extracting(AggregatedActivityRecordDTO::x)
                .containsExactly(500D, 2_000D);
    }

    @Test
    void rejectsInvalidRecordAggregationParameters() {
        ActivityService service = new ActivityService(
                mock(ActivityRepository.class), mock(FitActivityParser.class));

        assertThatThrownBy(() -> service.getActivityRecords(42L, "invalid", 0, 100, 10))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        exception -> assertThat(exception.getStatusCode())
                                .isEqualTo(HttpStatus.BAD_REQUEST));
        assertThatThrownBy(() -> service.getActivityRecords(42L, "distance", 100, 0, 10))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        exception -> assertThat(exception.getStatusCode())
                                .isEqualTo(HttpStatus.BAD_REQUEST));
        assertThatThrownBy(() -> service.getActivityRecords(42L, "distance", 0, 100, 2_001))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        exception -> assertThat(exception.getStatusCode())
                                .isEqualTo(HttpStatus.BAD_REQUEST));
    }

    @Test
    void recalculatesTimePaceWithWindowInSeconds() {
        ActivityRepository repository = mock(ActivityRepository.class);
        Activity activity = activityWithPaceRecords();
        when(repository.findById(42L)).thenReturn(Optional.of(activity));
        ActivityService service = new ActivityService(repository, mock(FitActivityParser.class));

        service.recalculatePace(42L, "time", 30);

        assertThat(activity.getRecords().get(1).getPaceT()).isEqualTo(Duration.ofMinutes(5));
        assertThat(activity.getRecords().get(1).getPaceD()).isNull();
    }

    @Test
    void recalculatesDistancePaceWithWindowInMetres() {
        ActivityRepository repository = mock(ActivityRepository.class);
        Activity activity = activityWithPaceRecords();
        when(repository.findById(42L)).thenReturn(Optional.of(activity));
        ActivityService service = new ActivityService(repository, mock(FitActivityParser.class));

        service.recalculatePace(42L, "distance", 100);

        assertThat(activity.getRecords().get(1).getPaceD()).isEqualTo(Duration.ofMinutes(5));
        assertThat(activity.getRecords().get(1).getPaceT()).isNull();
    }

    @Test
    void rejectsInvalidPaceRecalculationParameters() {
        ActivityRepository repository = mock(ActivityRepository.class);
        when(repository.findById(42L)).thenReturn(Optional.of(new Activity()));
        ActivityService service = new ActivityService(repository, mock(FitActivityParser.class));

        assertThatThrownBy(() -> service.recalculatePace(42L, "other", 30))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        exception -> assertThat(exception.getStatusCode())
                                .isEqualTo(HttpStatus.BAD_REQUEST));
        assertThatThrownBy(() -> service.recalculatePace(42L, "time", 0))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        exception -> assertThat(exception.getStatusCode())
                                .isEqualTo(HttpStatus.BAD_REQUEST));
    }

    @Test
    void importsAndSavesFitActivity() {
        ActivityRepository repository = mock(ActivityRepository.class);
        FitActivityParser parser = mock(FitActivityParser.class);
        MockMultipartFile file = new MockMultipartFile(
                "file", "run.fit", "application/octet-stream", new byte[] { 1 });
        Activity parsed = new Activity();
        ActivityRecord first = new ActivityRecord();
        first.setRecordedAt(Instant.parse("2026-11-24T10:00:00Z"));
        first.setDistance(0F);
        ActivityRecord middle = new ActivityRecord();
        middle.setRecordedAt(Instant.parse("2026-11-24T10:00:15Z"));
        middle.setDistance(50F);
        ActivityRecord last = new ActivityRecord();
        last.setRecordedAt(Instant.parse("2026-11-24T10:00:30Z"));
        last.setDistance(100F);
        parsed.addRecord(first);
        parsed.addRecord(middle);
        parsed.addRecord(last);
        Activity saved = new Activity();
        when(parser.parse(any(InputStream.class))).thenReturn(parsed);
        when(repository.findByFitFileHash(any(String.class))).thenReturn(Optional.empty());
        when(repository.save(parsed)).thenReturn(saved);
        ActivityService service = new ActivityService(repository, parser);

        Activity result = service.importFitFile(file);

        assertThat(result).isSameAs(saved);
        assertThat(parsed.getFitFileHash()).hasSize(64);
        assertThat(middle.getPaceT()).isEqualTo(Duration.ofMinutes(5));
        assertThat(middle.getPaceD()).isEqualTo(Duration.ofMinutes(5));
        verify(repository).save(parsed);
    }

    @Test
    void reimportUpdatesExistingActivityAndReplacesRecords() {
        ActivityRepository repository = mock(ActivityRepository.class);
        FitActivityParser parser = mock(FitActivityParser.class);
        byte[] content = new byte[] { 1, 2, 3 };
        MockMultipartFile file = new MockMultipartFile(
                "file", "run.fit", "application/octet-stream", content);

        Activity existing = new Activity();
        existing.setId(10L);
        existing.setFitFileHash("039058c6f2c0cb492c533b0a4d14ef77cc0f78abccced5287d84a1a2011cfb81");
        existing.setName("Old name");
        existing.addRecord(new ActivityRecord());
        ActivityLap oldLap = new ActivityLap();
        oldLap.setLapIndex(0);
        existing.addLap(oldLap);

        Activity parsed = new Activity();
        parsed.setName("Updated name");
        parsed.setDistance(10F);
        ActivityRecord newRecord = new ActivityRecord();
        newRecord.setHeartRate(155);
        parsed.addRecord(newRecord);
        ActivityLap newLap = new ActivityLap();
        newLap.setLapIndex(1);
        parsed.addLap(newLap);

        when(parser.parse(any(InputStream.class))).thenReturn(parsed);
        when(repository.findByFitFileHash(existing.getFitFileHash())).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);
        ActivityService service = new ActivityService(repository, parser);

        Activity result = service.importFitFile(file);

        assertThat(result.getId()).isEqualTo(10L);
        assertThat(result.getName()).isEqualTo("Updated name");
        assertThat(result.getDistance()).isEqualTo(10F);
        assertThat(result.getRecords()).containsExactly(newRecord);
        assertThat(newRecord.getActivity()).isSameAs(existing);
        assertThat(result.getLaps()).containsExactly(newLap);
        assertThat(newLap.getActivity()).isSameAs(existing);
        verify(repository).flush();
        verify(repository).save(existing);
    }

    @Test
    void exposesCalculatedPacesInAggregatedRecordsAsMillisecondsPerKilometre() {
        ActivityRepository repository = mock(ActivityRepository.class);
        Activity activity = new Activity();
        ActivityRecord first = record(100, 140);
        first.setPaceT(Duration.ofMinutes(5));
        first.setPaceD(Duration.ofMinutes(4).plusSeconds(50));
        ActivityRecord second = record(200, 160);
        second.setPaceT(Duration.ofMinutes(5).plusSeconds(20));
        second.setPaceD(Duration.ofMinutes(5));
        activity.addRecord(first);
        activity.addRecord(second);
        when(repository.findById(42L)).thenReturn(Optional.of(activity));
        ActivityService service = new ActivityService(repository, mock(FitActivityParser.class));

        AggregatedActivityRecordDTO result = service.getActivityRecords(
                42L, "distance", 0, 500, 1).points().getFirst();

        assertThat(result.paceT()).isEqualTo(
                new AggregatedValueDTO(310_000D, 300_000D, 320_000D, 2));
        assertThat(result.paceD()).isEqualTo(
                new AggregatedValueDTO(295_000D, 290_000D, 300_000D, 2));
    }

    private ActivityRecord record(float distance, int heartRate) {
        ActivityRecord record = new ActivityRecord();
        record.setDistance(distance);
        record.setHeartRate(heartRate);
        return record;
    }

    private ActivitySummaryProjection summary(
            Object from,
            Object to,
            double distance,
            double durationSeconds,
            long activityCount) {
        return new TestActivitySummary(
                asInstant(from), asInstant(to), distance, durationSeconds, activityCount);
    }

    private Instant asInstant(Object value) {
        return value instanceof Instant instant ? instant : Instant.parse((String) value);
    }

    private record TestActivitySummary(
            Instant bucketFrom,
            Instant bucketTo,
            Double distance,
            Double durationSeconds,
            Long activityCount) implements ActivitySummaryProjection {
        @Override
        public Instant getBucketFrom() {
            return bucketFrom;
        }

        @Override
        public Instant getBucketTo() {
            return bucketTo;
        }

        @Override
        public Double getDistance() {
            return distance;
        }

        @Override
        public Double getDurationSeconds() {
            return durationSeconds;
        }

        @Override
        public Long getActivityCount() {
            return activityCount;
        }
    }

    private Activity activityWithPaceRecords() {
        Activity activity = new Activity();
        for (int index = 0; index < 3; index++) {
            ActivityRecord record = new ActivityRecord();
            record.setRecordedAt(Instant.parse("2026-11-24T10:00:00Z")
                    .plusSeconds(index * 15L));
            record.setDistance(index * 50F);
            activity.addRecord(record);
        }
        return activity;
    }
}
