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

    private Float distance;

    @JdbcTypeCode(SqlTypes.INTERVAL_SECOND)
    @Column(name = "average_pace", columnDefinition = "INTERVAL")
    private Duration averagePace;

    private Long totalStrides;

    private Float enhancedAverageSpeed;
    private Float enhancedMaximumSpeed;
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

    private Integer normalizedPower;
    private Integer totalAscent;
    private Integer totalDescent;
    private Float averageVerticalOscillation;
    private Float averageStanceTime;
    private Float averageVerticalRatio;
    private Float averageStepLength;
    private Integer averageTemperature;
    private Integer minimumTemperature;
    private Integer maximumTemperature;
    private Integer totalCalories;
    private Integer metabolicCalories;
    private Float enhancedAverageAltitude;
    private Float enhancedMinimumAltitude;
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
