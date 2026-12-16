package ch.joelbytes.runstack.activity;

import java.time.Duration;
import java.time.Instant;

public record ActivityLapDTO(
        Long id,
        Integer lapIndex,
        Instant startedAt,
        Duration elapsedDuration,
        Duration timerDuration,
        Float distance,
        Duration averagePace,
        Long totalStrides,
        Float enhancedAverageSpeed,
        Float enhancedMaximumSpeed,
        Float averageGradeAdjustedSpeed,
        Integer averageHeartRate,
        Integer maximumHeartRate,
        Integer averageCadence,
        Integer maximumCadence,
        Integer averagePower,
        Integer maximumPower,
        Integer normalizedPower,
        Integer totalAscent,
        Integer totalDescent,
        Float averageVerticalOscillation,
        Float averageStanceTime,
        Float averageVerticalRatio,
        Float averageStepLength,
        Integer averageTemperature,
        Integer minimumTemperature,
        Integer maximumTemperature,
        Integer totalCalories,
        Integer metabolicCalories,
        Float enhancedAverageAltitude,
        Float enhancedMinimumAltitude,
        Float enhancedMaximumAltitude
) {
}
