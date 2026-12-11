package ch.joelbytes.runstack.connectapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.junit.jupiter.api.Test;

import ch.joelbytes.runstack.activity.ActivityService;

class ConnectApiServiceTests {
    private static final Instant PREVIOUS_SYNC = Instant.parse("2026-12-01T09:00:00Z");
    private static final Instant SYNC_TIME = Instant.parse("2026-12-03T10:30:00Z");

    @Test
    void downloadsImportsAndAdvancesTheCursorAfterACompleteSync() throws IOException {
        ConnectApiClient client = mock(ConnectApiClient.class);
        ConnectApiSyncStateRepository repository = mock(ConnectApiSyncStateRepository.class);
        ActivityService activityService = mock(ActivityService.class);
        ConnectApiSyncState state = state();
        byte[] firstFit = { 1, 2 };
        byte[] secondFit = { 3, 4 };
        when(repository.findById((short) 1)).thenReturn(Optional.of(state));
        when(client.obtainAccessToken()).thenReturn("token");
        when(client.searchActivities(
                "token", LocalDate.parse("2026-12-01"), LocalDate.parse("2026-12-03"), 0, 20))
                .thenReturn(List.of(new SummarizedActivityDTO(11L), new SummarizedActivityDTO(12L)));
        when(client.downloadActivity("token", 11L)).thenReturn(zip("11_ACTIVITY.fit", firstFit));
        when(client.downloadActivity("token", 12L)).thenReturn(zip("12_ACTIVITY.fit", secondFit));
        ConnectApiService service = service(client, repository, activityService);

        ConnectApiSyncResultDTO result = service.loadNewActivities();

        assertThat(result.activitiesFound()).isEqualTo(2);
        assertThat(result.activitiesImported()).isEqualTo(2);
        assertThat(result.previousSyncAt()).isEqualTo(PREVIOUS_SYNC);
        assertThat(result.syncedAt()).isEqualTo(SYNC_TIME);
        verify(activityService).importFitFile("11_ACTIVITY.fit", firstFit);
        verify(activityService).importFitFile("12_ACTIVITY.fit", secondFit);
        assertThat(state.getLastSuccessfulSyncAt()).isEqualTo(SYNC_TIME);
        verify(repository).save(state);
    }

    @Test
    void doesNotAdvanceTheCursorWhenAnImportFails() throws IOException {
        ConnectApiClient client = mock(ConnectApiClient.class);
        ConnectApiSyncStateRepository repository = mock(ConnectApiSyncStateRepository.class);
        ActivityService activityService = mock(ActivityService.class);
        ConnectApiSyncState state = state();
        when(repository.findById((short) 1)).thenReturn(Optional.of(state));
        when(client.obtainAccessToken()).thenReturn("token");
        when(client.searchActivities(
                "token", LocalDate.parse("2026-12-01"), LocalDate.parse("2026-12-03"), 0, 20))
                .thenReturn(List.of(new SummarizedActivityDTO(11L)));
        when(client.downloadActivity("token", 11L)).thenReturn(zip("11_ACTIVITY.fit", new byte[] { 1 }));
        when(activityService.importFitFile("11_ACTIVITY.fit", new byte[] { 1 }))
                .thenThrow(new IllegalStateException("import failed"));
        ConnectApiService service = service(client, repository, activityService);

        assertThatThrownBy(service::loadNewActivities)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("import failed");

        assertThat(state.getLastSuccessfulSyncAt()).isEqualTo(PREVIOUS_SYNC);
        verify(repository, never()).save(state);
    }

    private ConnectApiService service(
            ConnectApiClient client,
            ConnectApiSyncStateRepository repository,
            ActivityService activityService) {
        return new ConnectApiService(
                client,
                repository,
                activityService,
                Clock.fixed(SYNC_TIME, ZoneOffset.UTC));
    }

    private ConnectApiSyncState state() {
        ConnectApiSyncState state = new ConnectApiSyncState();
        state.setId((short) 1);
        state.setLastSuccessfulSyncAt(PREVIOUS_SYNC);
        return state;
    }

    private byte[] zip(String fileName, byte[] content) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(output)) {
            zip.putNextEntry(new ZipEntry(fileName));
            zip.write(content);
            zip.closeEntry();
        }
        return output.toByteArray();
    }
}
