package ch.joelbytes.runstack.activity;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final FitActivityParser fitActivityParser;

    public ActivityService(
        ActivityRepository activityRepository,
        FitActivityParser fitActivityParser
    ) {
        this.activityRepository = activityRepository;
        this.fitActivityParser = fitActivityParser;
    }

    public Page<Activity> getAllActivities(Pageable pageable) {
        return activityRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public List<ActivitySummaryDTO> getActivitySummaries(
        Instant from,
        Instant to,
        String intervalValue
    ) {
        if (from == null || to == null || !to.isAfter(from)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "to must be after from");
        }

        ActivitySummaryInterval interval;
        try {
            interval = ActivitySummaryInterval.from(intervalValue);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage(), exception);
        }

        String bucketUnit = switch (interval) {
            case DAY -> "day";
            case WEEK -> "week";
            case MONTH -> "month";
        };
        String bucketDuration = switch (interval) {
            case DAY -> "1 day";
            case WEEK -> "1 week";
            case MONTH -> "1 month";
        };
        return activityRepository
                .summarizeByInterval(from, to, bucketUnit, bucketDuration)
                .stream()
                .map(summary -> {
                    return new ActivitySummaryDTO(
                        summary.getBucketFrom(),
                        summary.getBucketTo(),
                        summary.getDistance(),
                        Duration.ofMillis(Math.round(summary.getDurationSeconds() * 1_000)),
                        summary.getActivityCount());
                    })
                .toList();
    }

    public Activity getActivity(long id) {
        return activityRepository.findById(id)
                .orElseThrow(() -> new ActivityNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<ActivityLap> getActivityLaps(long id) {
        return List.copyOf(getActivity(id).getLaps());
    }

    @Transactional(readOnly = true)
    public AggregatedActivityRecordsDTO getActivityRecords(
        long id,
        String axisValue,
        double from,
        double to,
        int maxPoints
    ) {
        ActivityRecordAxis axis;
        try {
            axis = ActivityRecordAxis.from(axisValue);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage(), exception);
        }
        if (!Double.isFinite(from) || !Double.isFinite(to) || to <= from) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "to must be greater than from");
        }
        if (maxPoints < 1 || maxPoints > 2_000) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "maxPoints must be between 1 and 2000");
        }

        return ActivityRecordAggregator.aggregate(getActivity(id), axis, from, to, maxPoints);
    }

    @Transactional
    public void recalculatePace(long id, String paceType, double window) {
        if (!Double.isFinite(window) || window <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "window must be positive");
        }

        Activity activity = getActivity(id);
        switch (paceType.toLowerCase(Locale.ROOT)) {
            case "time" -> {
                double windowNanos = window * 1_000_000_000D;
                if (windowNanos > Long.MAX_VALUE) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "time window is too large");
                }
                ActivityRecordPaceCalculator.calculateTimePaces(
                        activity, Duration.ofNanos(Math.round(windowNanos)));
            }
            case "distance" -> {
                ActivityRecordPaceCalculator.calculateDistancePaces(
                    activity, window);
            }
            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "pace type must be either 'time' or 'distance'");
        }
    }

    @Transactional
    public Activity importFitFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidFitFileException("A non-empty FIT file is required");
        }

        try {
            return importFitFile(file.getOriginalFilename(), file.getBytes());
        } catch (IOException exception) {
            throw new InvalidFitFileException("The uploaded FIT file could not be read", exception);
        }
    }

    @Transactional
    public Activity importFitFile(String fileName, byte[] fileContent) {
        if (fileContent == null || fileContent.length == 0) {
            throw new InvalidFitFileException("A non-empty FIT file is required");
        }
        if (fileName != null && !fileName.toLowerCase(Locale.ROOT).endsWith(".fit")) {
            throw new InvalidFitFileException("A FIT file is required");
        }

        String fileHash = sha256(fileContent);
        Activity parsedActivity = fitActivityParser.parse(new ByteArrayInputStream(fileContent));
        ActivityRecordPaceCalculator.calculatePaces(parsedActivity);

        return activityRepository.findByFitFileHash(fileHash)
            .map(existingActivity -> update(existingActivity, parsedActivity))
            .orElseGet(() -> {
                parsedActivity.setFitFileHash(fileHash);
                return activityRepository.save(parsedActivity);
            });
    }

    private Activity update(Activity existing, Activity parsed) {
        List<ActivityLap> newLaps = List.copyOf(parsed.getLaps());

        existing.setName(parsed.getName());
        existing.setDate(parsed.getDate());
        existing.setDistance(parsed.getDistance());
        existing.setDuration(parsed.getDuration());
        existing.setAveragePace(parsed.getAveragePace());
        existing.setTimerDuration(parsed.getTimerDuration());
        existing.setTotalStrides(parsed.getTotalStrides());
        existing.setEnhancedAverageSpeed(parsed.getEnhancedAverageSpeed());
        existing.setEnhancedMaximumSpeed(parsed.getEnhancedMaximumSpeed());
        existing.setAverageGradeAdjustedSpeed(parsed.getAverageGradeAdjustedSpeed());
        existing.setAveragePower(parsed.getAveragePower());
        existing.setMaximumPower(parsed.getMaximumPower());
        existing.setNormalizedPower(parsed.getNormalizedPower());
        existing.setTotalAscent(parsed.getTotalAscent());
        existing.setTotalDescent(parsed.getTotalDescent());
        existing.setAverageVerticalOscillation(parsed.getAverageVerticalOscillation());
        existing.setAverageStanceTime(parsed.getAverageStanceTime());
        existing.setAverageVerticalRatio(parsed.getAverageVerticalRatio());
        existing.setAverageStepLength(parsed.getAverageStepLength());
        existing.setAverageHeartRate(parsed.getAverageHeartRate());
        existing.setMaximumHeartRate(parsed.getMaximumHeartRate());
        existing.setAverageRunningCadence(parsed.getAverageRunningCadence());
        existing.setMaximumRunningCadence(parsed.getMaximumRunningCadence());
        existing.setAverageTemperature(parsed.getAverageTemperature());
        existing.setMinimumTemperature(parsed.getMinimumTemperature());
        existing.setMaximumTemperature(parsed.getMaximumTemperature());
        existing.setTotalTrainingEffect(parsed.getTotalTrainingEffect());
        existing.setTotalAnaerobicTrainingEffect(parsed.getTotalAnaerobicTrainingEffect());
        existing.setTotalCalories(parsed.getTotalCalories());
        existing.setMetabolicCalories(parsed.getMetabolicCalories());
        existing.replaceRecords(parsed.getRecords());

        existing.clearLaps();
        activityRepository.flush();
        newLaps.forEach(existing::addLap);

        return activityRepository.save(existing);
    }

    private String sha256(byte[] content) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(content));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }
}
