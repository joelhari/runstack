package ch.joelbytes.runstack.connectapi;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import ch.joelbytes.runstack.activity.ActivityService;

@Service
public class ConnectApiService {
    private static final short SYNC_STATE_ID = 1;
    private static final int PAGE_SIZE = 20;

    private final ConnectApiClient connectApiClient;
    private final ConnectApiSyncStateRepository syncStateRepository;
    private final ActivityService activityService;
    private final Clock clock;

    public ConnectApiService(
        ConnectApiClient connectApiClient,
        ConnectApiSyncStateRepository syncStateRepository,
        ActivityService activityService,
        Clock connectApiClock
    ) {
        this.connectApiClient = connectApiClient;
        this.syncStateRepository = syncStateRepository;
        this.activityService = activityService;
        this.clock = connectApiClock;
    }

    public synchronized ConnectApiSyncResultDTO loadNewActivities() {
        ConnectApiSyncState state = syncStateRepository.findById(SYNC_STATE_ID)
            .orElseThrow(() -> new IllegalStateException("Connect API sync state is missing"));
        Instant previousSyncAt = state.getLastSuccessfulSyncAt();
        Instant syncStartedAt = clock.instant();
        LocalDate startDate = previousSyncAt.atZone(ZoneOffset.UTC).toLocalDate();
        LocalDate endDate = syncStartedAt.atZone(ZoneOffset.UTC).toLocalDate();

        String accessToken = connectApiClient.obtainAccessToken();
        List<SummarizedActivityDTO> activities = findAllActivities(
                accessToken, startDate, endDate);

        int imported = 0;
        for (SummarizedActivityDTO activity : activities) {
            if (activity.activityId() == null || activity.activityId() <= 0) {
                throw new ConnectApiException("Garmin returned an activity without a valid ID");
            }
            byte[] archive = connectApiClient.downloadActivity(accessToken, activity.activityId());
            FitFileArchive.ExtractedFitFile fitFile =
                    FitFileArchive.extract(archive, activity.activityId());
            activityService.importFitFile(fitFile.fileName(), fitFile.content());
            imported++;
        }

        state.setLastSuccessfulSyncAt(syncStartedAt);
        syncStateRepository.save(state);
        return new ConnectApiSyncResultDTO(
                activities.size(), imported, previousSyncAt, syncStartedAt);
    }

    private List<SummarizedActivityDTO> findAllActivities(
        String accessToken,
        LocalDate startDate,
        LocalDate endDate
    ) {
        List<SummarizedActivityDTO> allActivities = new ArrayList<>();
        int start = 0;
        while (true) {
            List<SummarizedActivityDTO> page = connectApiClient.searchActivities(
                    accessToken, startDate, endDate, start, PAGE_SIZE);
            allActivities.addAll(page);
            if (page.size() < PAGE_SIZE) {
                return allActivities;
            }
            start += page.size();
        }
    }
}
