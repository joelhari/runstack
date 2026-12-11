package ch.joelbytes.runstack.activity;

import java.time.Instant;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("api/v1/activity")
public class ActivityController {

    private final ActivityMapper activityMapper;
    private final ActivityService activityService;

    public ActivityController(
        ActivityMapper activityMapper,
        ActivityService activityService
    ) {
        this.activityMapper = activityMapper;
        this.activityService = activityService;
    }

    @GetMapping
    public ResponseEntity<Page<ActivityDTO>> getAllActivities(
        @PageableDefault(size = 20, sort = "date", direction = Sort.Direction.DESC)
        Pageable pageable
    ) {
        Page<ActivityDTO> activityDTOs = activityService.getAllActivities(pageable)
                .map(activityMapper::toActivityDTO);
        return ResponseEntity.ok().body(activityDTOs);
    }

    @GetMapping("/summaries")
    public ResponseEntity<List<ActivitySummaryDTO>> getActivitySummaries(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
        @RequestParam String interval
    ) {
        return ResponseEntity.ok(activityService.getActivitySummaries(from, to, interval));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ActivityDTO> getActivity(@PathVariable long id) {
        Activity activity = activityService.getActivity(id);
        return ResponseEntity.ok(activityMapper.toActivityDTO(activity));
    }

    @GetMapping("/{id}/laps")
    public ResponseEntity<List<ActivityLapDTO>> getActivityLaps(@PathVariable long id) {
        List<ActivityLapDTO> laps = activityService.getActivityLaps(id).stream()
                .map(activityMapper::toActivityLapDTO)
                .toList();
        return ResponseEntity.ok(laps);
    }

    @GetMapping("/{id}/records")
    public ResponseEntity<AggregatedActivityRecordsDTO> getActivityRecords(
        @PathVariable long id,
        @RequestParam String axis,
        @RequestParam double from,
        @RequestParam double to,
        @RequestParam int maxPoints
    ) {
        return ResponseEntity.ok(activityService.getActivityRecords(id, axis, from, to, maxPoints));
    }

    @PostMapping("/{id}/records/pace/{paceType}/recalculate")
    public ResponseEntity<Void> recalculatePace(
        @PathVariable long id,
        @PathVariable String paceType,
        @RequestParam double window
    ) {
        activityService.recalculatePace(id, paceType, window);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ActivityDTO> importFitFile(@RequestPart("file") MultipartFile file) {
        Activity activity = activityService.importFitFile(file);
        return ResponseEntity.status(HttpStatus.CREATED).body(activityMapper.toActivityDTO(activity));
    }
}
