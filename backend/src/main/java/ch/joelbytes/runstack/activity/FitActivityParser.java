package ch.joelbytes.runstack.activity;

import java.io.InputStream;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.garmin.fit.FitRuntimeException;
import com.garmin.fit.LapMesg;
import com.garmin.fit.MesgBroadcaster;
import com.garmin.fit.RecordMesg;
import com.garmin.fit.SessionMesg;

@Component
public class FitActivityParser {

    private static final double SEMICIRCLES_TO_DEGREES = 180D / 2_147_483_648D;

    public Activity parse(InputStream inputStream) {
        List<SessionMesg> sessions = new ArrayList<>();
        List<ActivityRecord> records = new ArrayList<>();
        List<ActivityLap> laps = new ArrayList<>();

        try {
            MesgBroadcaster broadcaster = new MesgBroadcaster();
            broadcaster.addListener((SessionMesg session) -> sessions.add(session));
            broadcaster.addListener((RecordMesg record) -> records.add(fromRecord(record)));
            broadcaster.addListener((LapMesg lap) -> laps.add(fromLap(lap)));
            broadcaster.run(inputStream);
        } catch (FitRuntimeException exception) {
            throw new InvalidFitFileException("The uploaded file is not a valid FIT file", exception);
        }

        if (sessions.isEmpty()) {
            throw new InvalidFitFileException("The FIT file does not contain an activity session");
        }

        Activity activity = fromSession(sessions.getFirst());
        records.forEach(activity::addRecord);
        laps.forEach(activity::addLap);
        return activity;
    }

    Activity fromSession(SessionMesg session) {
        if (session.getStartTime() == null
                || session.getTotalDistance() == null
                || session.getTotalElapsedTime() == null) {
            throw new InvalidFitFileException("The FIT session is missing its time, distance, or duration");
        }

        float distanceInMetres = session.getTotalDistance();
        float elapsedSeconds = session.getTotalElapsedTime();

        Activity activity = new Activity();
        activity.setName(defaultName(session));
        activity.setDate(session.getStartTime().getInstant());
        activity.setDistance(distanceInMetres / 1_000F);
        activity.setDuration(durationFromSeconds(elapsedSeconds));
        activity.setTimerDuration(durationFromSeconds(session.getTotalTimerTime()));
        activity.setTotalStrides(session.getTotalStrides());
        activity.setEnhancedAverageSpeed(session.getEnhancedAvgSpeed());
        activity.setEnhancedMaximumSpeed(session.getEnhancedMaxSpeed());
        activity.setAverageGradeAdjustedSpeed(session.getAvgGradeAdjustedSpeed());
        activity.setAveragePower(session.getAvgPower());
        activity.setMaximumPower(session.getMaxPower());
        activity.setNormalizedPower(session.getNormalizedPower());
        activity.setTotalAscent(session.getTotalAscent());
        activity.setTotalDescent(session.getTotalDescent());
        activity.setAverageVerticalOscillation(session.getAvgVerticalOscillation());
        activity.setAverageStanceTime(session.getAvgStanceTime());
        activity.setAverageVerticalRatio(session.getAvgVerticalRatio());
        activity.setAverageStepLength(session.getAvgStepLength());
        activity.setAverageHeartRate(toInteger(session.getAvgHeartRate()));
        activity.setMaximumHeartRate(toInteger(session.getMaxHeartRate()));
        activity.setAverageRunningCadence(toInteger(session.getAvgRunningCadence()));
        activity.setMaximumRunningCadence(toInteger(session.getMaxRunningCadence()));
        activity.setAverageTemperature(toInteger(session.getAvgTemperature()));
        activity.setMinimumTemperature(toInteger(session.getMinTemperature()));
        activity.setMaximumTemperature(toInteger(session.getMaxTemperature()));
        activity.setTotalTrainingEffect(session.getTotalTrainingEffect());
        activity.setTotalAnaerobicTrainingEffect(session.getTotalAnaerobicTrainingEffect());
        activity.setTotalCalories(session.getTotalCalories());
        activity.setMetabolicCalories(session.getMetabolicCalories());
        if (distanceInMetres > 0) {
            activity.setAveragePace(Duration.ofMillis(
                    Math.round(elapsedSeconds * 1_000_000D / distanceInMetres)));
        }
        return activity;
    }

    ActivityRecord fromRecord(RecordMesg message) {
        ActivityRecord record = new ActivityRecord();
        if (message.getTimestamp() != null) {
            record.setRecordedAt(message.getTimestamp().getInstant());
        }
        record.setLatitude(toDegrees(message.getPositionLat()));
        record.setLongitude(toDegrees(message.getPositionLong()));
        record.setAltitude(message.getEnhancedAltitude());
        record.setHeartRate(toInteger(message.getHeartRate()));
        record.setSpeed(message.getEnhancedSpeed());
        record.setDistance(message.getDistance());
        record.setCadence(toInteger(message.getCadence()));
        record.setPower(message.getPower());
        record.setTemperature(toInteger(message.getTemperature()));
        record.setVerticalOscillation(message.getVerticalOscillation());
        record.setGroundContactTimeMs(message.getStanceTime());
        record.setVerticalRatio(message.getVerticalRatio());
        record.setStepLength(message.getStepLength());

        return record;
    }

    ActivityLap fromLap(LapMesg message) {
        ActivityLap lap = new ActivityLap();
        lap.setLapIndex(message.getMessageIndex());
        if (message.getStartTime() != null) {
            lap.setStartedAt(message.getStartTime().getInstant());
        }
        lap.setElapsedDuration(durationFromSeconds(message.getTotalElapsedTime()));
        lap.setTimerDuration(durationFromSeconds(message.getTotalTimerTime()));
        lap.setDistance(message.getTotalDistance());
        lap.setTotalStrides(message.getTotalStrides());
        lap.setEnhancedAverageSpeed(message.getEnhancedAvgSpeed());
        lap.setEnhancedMaximumSpeed(message.getEnhancedMaxSpeed());
        lap.setAverageGradeAdjustedSpeed(message.getAvgGradeAdjustedSpeed());
        lap.setAverageHeartRate(toInteger(message.getAvgHeartRate()));
        lap.setMaximumHeartRate(toInteger(message.getMaxHeartRate()));
        lap.setAverageCadence(toInteger(message.getAvgCadence()));
        lap.setMaximumCadence(toInteger(message.getMaxCadence()));
        lap.setAveragePower(message.getAvgPower());
        lap.setMaximumPower(message.getMaxPower());
        lap.setNormalizedPower(message.getNormalizedPower());
        lap.setTotalAscent(message.getTotalAscent());
        lap.setTotalDescent(message.getTotalDescent());
        lap.setAverageVerticalOscillation(message.getAvgVerticalOscillation());
        lap.setAverageStanceTime(message.getAvgStanceTime());
        lap.setAverageVerticalRatio(message.getAvgVerticalRatio());
        lap.setAverageStepLength(message.getAvgStepLength());
        lap.setAverageTemperature(toInteger(message.getAvgTemperature()));
        lap.setMinimumTemperature(toInteger(message.getMinTemperature()));
        lap.setMaximumTemperature(toInteger(message.getMaxTemperature()));
        lap.setTotalCalories(message.getTotalCalories());
        lap.setMetabolicCalories(message.getMetabolicCalories());
        lap.setEnhancedAverageAltitude(message.getEnhancedAvgAltitude());
        lap.setEnhancedMinimumAltitude(message.getEnhancedMinAltitude());
        lap.setEnhancedMaximumAltitude(message.getEnhancedMaxAltitude());

        if (message.getTotalTimerTime() != null
                && message.getTotalDistance() != null
                && message.getTotalDistance() > 0) {
            lap.setAveragePace(Duration.ofMillis(Math.round(
                    message.getTotalTimerTime() * 1_000_000D / message.getTotalDistance())));
        }
        return lap;
    }

    private Double toDegrees(Integer semicircles) {
        return semicircles == null ? null : semicircles * SEMICIRCLES_TO_DEGREES;
    }

    private Integer toInteger(Number value) {
        return value == null ? null : value.intValue();
    }

    private Duration durationFromSeconds(Float seconds) {
        return seconds == null ? null : Duration.ofMillis(Math.round(seconds * 1_000));
    }

    private String defaultName(SessionMesg session) {
        if (session.getSportProfileName() != null && !session.getSportProfileName().isBlank()) {
            return session.getSportProfileName();
        }
        if (session.getSport() != null) {
            String sport = session.getSport().name().toLowerCase().replace('_', ' ');
            return "Garmin " + sport;
        }
        return "Garmin activity";
    }
}
