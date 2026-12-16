package ch.joelbytes.runstack.activity;

import java.time.Duration;
import java.time.Instant;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "activity_lap")
public class ActivityLap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "activity_id", nullable = false)
    private Activity activity;

    @Column(name = "lap_index", nullable = false)
    private Integer lapIndex;

    @JdbcTypeCode(SqlTypes.TIMESTAMP)
    @Column(name = "started_at")
    private Instant startedAt;

    @JdbcTypeCode(SqlTypes.INTERVAL_SECOND)
    @Column(name = "elapsed_duration", columnDefinition = "INTERVAL")
    private Duration elapsedDuration;

    @JdbcTypeCode(SqlTypes.INTERVAL_SECOND)
    @Column(name = "timer_duration", columnDefinition = "INTERVAL")
    private Duration timerDuration;

    @Column(name = "distance")
    private Float distance;

    @JdbcTypeCode(SqlTypes.INTERVAL_SECOND)
    @Column(name = "average_pace", columnDefinition = "INTERVAL")
    private Duration averagePace;

    @Column(name = "total_strides")
    private Long totalStrides;

    @Column(name = "enhanced_average_speed")
    private Float enhancedAverageSpeed;
    
    @Column(name = "enhanced_maximum_speed")
    private Float enhancedMaximumSpeed;

    @Column(name = "average_grade_adjusted_speed")
    private Float averageGradeAdjustedSpeed;

    @Column(name = "average_heart_rate")
    private Integer averageHeartRate;

    @Column(name = "maximum_heart_rate")
    private Integer maximumHeartRate;

    @Column(name = "average_cadence")
    private Integer averageCadence;

    @Column(name = "maximum_cadence")
    private Integer maximumCadence;

    @Column(name = "average_power")
    private Integer averagePower;

    @Column(name = "maximum_power")
    private Integer maximumPower;

    @Column(name = "normalized_power")
    private Integer normalizedPower;

    @Column(name = "total_ascent")
    private Integer totalAscent;

    @Column(name = "total_descent")
    private Integer totalDescent;

    @Column(name = "average_vertical_oscillation")
    private Float averageVerticalOscillation;

    @Column(name = "average_stance_time")
    private Float averageStanceTime;

    @Column(name = "average_vertical_ratio")
    private Float averageVerticalRatio;

    @Column(name = "average_step_length")
    private Float averageStepLength;

    @Column(name = "average_temperature")
    private Integer averageTemperature;

    @Column(name = "minimum_temperature")
    private Integer minimumTemperature;

    @Column(name = "maximum_temperature")
    private Integer maximumTemperature;

    @Column(name = "total_calories")
    private Integer totalCalories;

    @Column(name = "metabolic_calories")
    private Integer metabolicCalories;

    @Column(name = "enhanced_average_altitude")
    private Float enhancedAverageAltitude;

    @Column(name = "enhanced_minimum_altitude")
    private Float enhancedMinimumAltitude;

    @Column(name = "enhanced_maximum_altitude")
    private Float enhancedMaximumAltitude;

    public Long getId() {
        return id;
    }
    public Activity getActivity() {
        return activity;
    }
    public void setActivity(Activity activity) {
        this.activity = activity;
    }
    public Integer getLapIndex() {
        return lapIndex;
    }
    public void setLapIndex(Integer lapIndex) {
        this.lapIndex = lapIndex;
    }
    public Instant getStartedAt() {
        return startedAt;
    }
    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }
    public Duration getElapsedDuration() {
        return elapsedDuration;
    }
    public void setElapsedDuration(Duration elapsedDuration) {
        this.elapsedDuration = elapsedDuration;
    }
    public Duration getTimerDuration() {
        return timerDuration;
    }
    public void setTimerDuration(Duration timerDuration) {
        this.timerDuration = timerDuration;
    }
    public Float getDistance() {
        return distance;
    }
    public void setDistance(Float distance) {
        this.distance = distance;
    }
    public Duration getAveragePace() {
        return averagePace;
    }
    public void setAveragePace(Duration averagePace) {
        this.averagePace = averagePace;
    }
    public Long getTotalStrides() {
        return totalStrides;
    }
    public void setTotalStrides(Long totalStrides) {
        this.totalStrides = totalStrides;
    }
    public Float getEnhancedAverageSpeed() {
        return enhancedAverageSpeed;
    }
    public void setEnhancedAverageSpeed(Float enhancedAverageSpeed) {
        this.enhancedAverageSpeed = enhancedAverageSpeed;
    }
    public Float getEnhancedMaximumSpeed() {
        return enhancedMaximumSpeed;
    }
    public void setEnhancedMaximumSpeed(Float enhancedMaximumSpeed) {
        this.enhancedMaximumSpeed = enhancedMaximumSpeed;
    }
    public Float getAverageGradeAdjustedSpeed() {
        return averageGradeAdjustedSpeed;
    }
    public void setAverageGradeAdjustedSpeed(Float averageGradeAdjustedSpeed) {
        this.averageGradeAdjustedSpeed = averageGradeAdjustedSpeed;
    }
    public Integer getAverageHeartRate() {
        return averageHeartRate;
    }
    public void setAverageHeartRate(Integer averageHeartRate) {
        this.averageHeartRate = averageHeartRate;
    }
    public Integer getMaximumHeartRate() {
        return maximumHeartRate;
    }
    public void setMaximumHeartRate(Integer maximumHeartRate) {
        this.maximumHeartRate = maximumHeartRate;
    }
    public Integer getAverageCadence() {
        return averageCadence;
    }
    public void setAverageCadence(Integer averageCadence) {
        this.averageCadence = averageCadence;
    }
    public Integer getMaximumCadence() {
        return maximumCadence;
    }
    public void setMaximumCadence(Integer maximumCadence) {
        this.maximumCadence = maximumCadence;
    }
    public Integer getAveragePower() {
        return averagePower;
    }
    public void setAveragePower(Integer averagePower) {
        this.averagePower = averagePower;
    }
    public Integer getMaximumPower() {
        return maximumPower;
    }
    public void setMaximumPower(Integer maximumPower) {
        this.maximumPower = maximumPower;
    }
    public Integer getNormalizedPower() {
        return normalizedPower;
    }
    public void setNormalizedPower(Integer normalizedPower) {
        this.normalizedPower = normalizedPower;
    }
    public Integer getTotalAscent() {
        return totalAscent;
    }
    public void setTotalAscent(Integer totalAscent) {
        this.totalAscent = totalAscent;
    }
    public Integer getTotalDescent() {
        return totalDescent;
    }
    public void setTotalDescent(Integer totalDescent) {
        this.totalDescent = totalDescent;
    }
    public Float getAverageVerticalOscillation() {
        return averageVerticalOscillation;
    }
    public void setAverageVerticalOscillation(Float averageVerticalOscillation) {
        this.averageVerticalOscillation = averageVerticalOscillation;
    }
    public Float getAverageStanceTime() {
        return averageStanceTime;
    }
    public void setAverageStanceTime(Float averageStanceTime) {
        this.averageStanceTime = averageStanceTime;
    }
    public Float getAverageVerticalRatio() {
        return averageVerticalRatio;
    }
    public void setAverageVerticalRatio(Float averageVerticalRatio) {
        this.averageVerticalRatio = averageVerticalRatio;
    }
    public Float getAverageStepLength() {
        return averageStepLength;
    }
    public void setAverageStepLength(Float averageStepLength) {
        this.averageStepLength = averageStepLength;
    }
    public Integer getAverageTemperature() {
        return averageTemperature;
    }
    public void setAverageTemperature(Integer averageTemperature) {
        this.averageTemperature = averageTemperature;
    }
    public Integer getMinimumTemperature() {
        return minimumTemperature;
    }
    public void setMinimumTemperature(Integer minimumTemperature) {
        this.minimumTemperature = minimumTemperature;
    }
    public Integer getMaximumTemperature() {
        return maximumTemperature;
    }
    public void setMaximumTemperature(Integer maximumTemperature) {
        this.maximumTemperature = maximumTemperature;
    }
    public Integer getTotalCalories() {
        return totalCalories;
    }
    public void setTotalCalories(Integer totalCalories) {
        this.totalCalories = totalCalories;
    }
    public Integer getMetabolicCalories() {
        return metabolicCalories;
    }
    public void setMetabolicCalories(Integer metabolicCalories) {
        this.metabolicCalories = metabolicCalories;
    }
    public Float getEnhancedAverageAltitude() {
        return enhancedAverageAltitude;
    }
    public void setEnhancedAverageAltitude(Float enhancedAverageAltitude) {
        this.enhancedAverageAltitude = enhancedAverageAltitude;
    }
    public Float getEnhancedMinimumAltitude() {
        return enhancedMinimumAltitude;
    }
    public void setEnhancedMinimumAltitude(Float enhancedMinimumAltitude) {
        this.enhancedMinimumAltitude = enhancedMinimumAltitude;
    }
    public Float getEnhancedMaximumAltitude() {
        return enhancedMaximumAltitude;
    }
    public void setEnhancedMaximumAltitude(Float enhancedMaximumAltitude) {
        this.enhancedMaximumAltitude = enhancedMaximumAltitude;
    }
}
