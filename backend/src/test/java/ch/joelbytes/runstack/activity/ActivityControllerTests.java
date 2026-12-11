package ch.joelbytes.runstack.activity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.time.Duration;
import java.time.Instant;

import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

class ActivityControllerTests {

    @Test
    void getsAllActivitiesAsDtos() {
        ActivityService service = mock(ActivityService.class);
        Activity activity = new Activity();
        activity.setId(42L);
        activity.setName("Morning run");
        when(service.getAllActivities(PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "date"))))
                .thenReturn(new PageImpl<>(List.of(activity)));
        ActivityController controller = new ActivityController(new ActivityMapper(), service);

        ResponseEntity<org.springframework.data.domain.Page<ActivityDTO>> response = controller.getAllActivities(
                PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "date")));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getContent()).singleElement().satisfies(activityDTO -> {
            assertThat(activityDTO.id()).isEqualTo(42L);
            assertThat(activityDTO.name()).isEqualTo("Morning run");
        });
    }

    @Test
    void getsActivitySummaries() {
        ActivityService service = mock(ActivityService.class);
        Instant from = Instant.parse("2026-11-01T00:00:00Z");
        Instant to = Instant.parse("2026-12-01T00:00:00Z");
        List<ActivitySummaryDTO> summaries = List.of(
                new ActivitySummaryDTO(from, to, 42_000, Duration.ofHours(4), 8));
        when(service.getActivitySummaries(from, to, "week")).thenReturn(summaries);
        ActivityController controller = new ActivityController(new ActivityMapper(), service);

        ResponseEntity<List<ActivitySummaryDTO>> response = controller.getActivitySummaries(
                from, to, "week");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(summaries);
    }

    @Test
    void getsOneActivityAsDto() {
        ActivityService service = mock(ActivityService.class);
        Activity activity = new Activity();
        activity.setId(42L);
        activity.setName("Morning run");
        when(service.getActivity(42L)).thenReturn(activity);
        ActivityController controller = new ActivityController(new ActivityMapper(), service);

        ResponseEntity<ActivityDTO> response = controller.getActivity(42L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().id()).isEqualTo(42L);
        assertThat(response.getBody().name()).isEqualTo("Morning run");
    }

    @Test
    void getsActivityLapsAsDtos() {
        ActivityService service = mock(ActivityService.class);
        ActivityLap lap = new ActivityLap();
        lap.setLapIndex(1);
        lap.setDistance(1_000F);
        lap.setAveragePace(Duration.ofMinutes(5));
        when(service.getActivityLaps(42L)).thenReturn(List.of(lap));
        ActivityController controller = new ActivityController(new ActivityMapper(), service);

        ResponseEntity<List<ActivityLapDTO>> response = controller.getActivityLaps(42L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).singleElement().satisfies(dto -> {
            assertThat(dto.lapIndex()).isEqualTo(1);
            assertThat(dto.distance()).isEqualTo(1_000F);
            assertThat(dto.averagePace()).isEqualTo(Duration.ofMinutes(5));
        });
    }

    @Test
    void getsAggregatedActivityRecords() {
        ActivityService service = mock(ActivityService.class);
        AggregatedActivityRecordsDTO records = new AggregatedActivityRecordsDTO(
                ActivityRecordAxis.DISTANCE, 0, 1_000, 10, 1, List.of());
        when(service.getActivityRecords(42L, "distance", 0, 1_000, 100)).thenReturn(records);
        ActivityController controller = new ActivityController(new ActivityMapper(), service);

        ResponseEntity<AggregatedActivityRecordsDTO> response = controller.getActivityRecords(
                42L, "distance", 0, 1_000, 100);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(records);
    }

    @Test
    void recalculatesAnActivityPace() {
        ActivityService service = mock(ActivityService.class);
        ActivityController controller = new ActivityController(new ActivityMapper(), service);

        ResponseEntity<Void> response = controller.recalculatePace(42L, "time", 30);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(service).recalculatePace(42L, "time", 30);
    }

    @Test
    void importsFitFileAndReturnsCreatedActivity() {
        ActivityService service = mock(ActivityService.class);
        MockMultipartFile file = new MockMultipartFile(
                "file", "run.fit", "application/octet-stream", new byte[] { 1 });
        Activity activity = new Activity();
        activity.setId(43L);
        activity.setName("Garmin running");
        when(service.importFitFile(file)).thenReturn(activity);
        ActivityController controller = new ActivityController(new ActivityMapper(), service);

        ResponseEntity<ActivityDTO> response = controller.importFitFile(file);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody().id()).isEqualTo(43L);
        assertThat(response.getBody().name()).isEqualTo("Garmin running");
    }
}
