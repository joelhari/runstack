package ch.joelbytes.runstack.activity;

import org.springframework.stereotype.Component;

@Component
public class ActivityMapper {
    
    public Activity toActivity(ActivityDTO activityDTO) {
        Activity activity = new Activity();
        activity.setId(activityDTO.id());
        activity.setFitFileHash(activityDTO.fitFileHash());
        activity.setName(activityDTO.name());
        activity.setDate(activityDTO.date());
        activity.setDistance(activityDTO.distance());
        activity.setDuration(activityDTO.duration());
        activity.setAveragePace(activityDTO.averagePace());
        activity.setTimerDuration(activityDTO.timerDuration());
        activity.setTotalStrides(activityDTO.totalStrides());
        activity.setEnhancedAverageSpeed(activityDTO.enhancedAverageSpeed());
        activity.setEnhancedMaximumSpeed(activityDTO.enhancedMaximumSpeed());
        activity.setAverageGradeAdjustedSpeed(activityDTO.averageGradeAdjustedSpeed());
        activity.setAveragePower(activityDTO.averagePower());
        activity.setMaximumPower(activityDTO.maximumPower());
        activity.setNormalizedPower(activityDTO.normalizedPower());
        activity.setTotalAscent(activityDTO.totalAscent());
        activity.setTotalDescent(activityDTO.totalDescent());
        activity.setAverageVerticalOscillation(activityDTO.averageVerticalOscillation());
        activity.setAverageStanceTime(activityDTO.averageStanceTime());
        activity.setAverageVerticalRatio(activityDTO.averageVerticalRatio());
        activity.setAverageStepLength(activityDTO.averageStepLength());
        activity.setAverageHeartRate(activityDTO.averageHeartRate());
        activity.setMaximumHeartRate(activityDTO.maximumHeartRate());
        activity.setAverageRunningCadence(activityDTO.averageRunningCadence());
        activity.setMaximumRunningCadence(activityDTO.maximumRunningCadence());
        activity.setAverageTemperature(activityDTO.averageTemperature());
        activity.setMinimumTemperature(activityDTO.minimumTemperature());
        activity.setMaximumTemperature(activityDTO.maximumTemperature());
        activity.setTotalTrainingEffect(activityDTO.totalTrainingEffect());
        activity.setTotalAnaerobicTrainingEffect(activityDTO.totalAnaerobicTrainingEffect());
        activity.setTotalCalories(activityDTO.totalCalories());
        activity.setMetabolicCalories(activityDTO.metabolicCalories());
        return activity;
    }

    public ActivityDTO toActivityDTO(Activity activity) {
        return new ActivityDTO(
                activity.getId(),
                activity.getFitFileHash(),
                activity.getName(),
                activity.getDate(),
                activity.getDistance(),
                activity.getDuration(),
                activity.getAveragePace(),
                activity.getTimerDuration(),
                activity.getTotalStrides(),
                activity.getEnhancedAverageSpeed(),
                activity.getEnhancedMaximumSpeed(),
                activity.getAverageGradeAdjustedSpeed(),
                activity.getAveragePower(),
                activity.getMaximumPower(),
                activity.getNormalizedPower(),
                activity.getTotalAscent(),
                activity.getTotalDescent(),
                activity.getAverageVerticalOscillation(),
                activity.getAverageStanceTime(),
                activity.getAverageVerticalRatio(),
                activity.getAverageStepLength(),
                activity.getAverageHeartRate(),
                activity.getMaximumHeartRate(),
                activity.getAverageRunningCadence(),
                activity.getMaximumRunningCadence(),
                activity.getAverageTemperature(),
                activity.getMinimumTemperature(),
                activity.getMaximumTemperature(),
                activity.getTotalTrainingEffect(),
                activity.getTotalAnaerobicTrainingEffect(),
                activity.getTotalCalories(),
                activity.getMetabolicCalories());
    }

    public ActivityLapDTO toActivityLapDTO(ActivityLap lap) {
        return new ActivityLapDTO(
                lap.getId(),
                lap.getLapIndex(),
                lap.getStartedAt(),
                lap.getElapsedDuration(),
                lap.getTimerDuration(),
                lap.getDistance(),
                lap.getAveragePace(),
                lap.getTotalStrides(),
                lap.getEnhancedAverageSpeed(),
                lap.getEnhancedMaximumSpeed(),
                lap.getAverageGradeAdjustedSpeed(),
                lap.getAverageHeartRate(),
                lap.getMaximumHeartRate(),
                lap.getAverageCadence(),
                lap.getMaximumCadence(),
                lap.getAveragePower(),
                lap.getMaximumPower(),
                lap.getNormalizedPower(),
                lap.getTotalAscent(),
                lap.getTotalDescent(),
                lap.getAverageVerticalOscillation(),
                lap.getAverageStanceTime(),
                lap.getAverageVerticalRatio(),
                lap.getAverageStepLength(),
                lap.getAverageTemperature(),
                lap.getMinimumTemperature(),
                lap.getMaximumTemperature(),
                lap.getTotalCalories(),
                lap.getMetabolicCalories(),
                lap.getEnhancedAverageAltitude(),
                lap.getEnhancedMinimumAltitude(),
                lap.getEnhancedMaximumAltitude());
    }

}
