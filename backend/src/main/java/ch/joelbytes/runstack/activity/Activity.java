package ch.joelbytes.runstack.activity;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.CascadeType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

@Entity
@Table(name = "activity")
public class Activity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "fit_file_hash", length = 64, unique = true)
    private String fitFileHash;

    @Column(name = "name")
    private String name;

    @CreationTimestamp
    @JdbcTypeCode(SqlTypes.TIMESTAMP)
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @JdbcTypeCode(SqlTypes.TIMESTAMP)
    @Column(name = "updated_at", nullable = false, updatable = true)
    private Instant updatedAt;

    @JdbcTypeCode(SqlTypes.TIMESTAMP)
    @Column(name = "date")
    private Instant date;

    @Column(name = "distance")
    private Float distance;

    @JdbcTypeCode(SqlTypes.INTERVAL_SECOND)
    @Column(name = "duration", columnDefinition = "INTERVAL")
    private Duration duration;

    @JdbcTypeCode(SqlTypes.INTERVAL_SECOND)
    @Column(name = "average_pace", columnDefinition = "INTERVAL")
    private Duration averagePace;

    @JdbcTypeCode(SqlTypes.INTERVAL_SECOND)
    @Column(name = "timer_duration", columnDefinition = "INTERVAL")
    private Duration timerDuration;

    @Column(name = "total_strides")
    private Long totalStrides;

    @Column(name = "enhanced_average_speed")
    private Float enhancedAverageSpeed;

    @Column(name = "enhanced_maximum_speed")
    private Float enhancedMaximumSpeed;

    @Column(name = "average_grade_adjusted_speed")
    private Float averageGradeAdjustedSpeed;
    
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

    @Column(name = "average_heart_rate")
    private Integer averageHeartRate;

    @Column(name = "maximum_heart_rate")
    private Integer maximumHeartRate;

    @Column(name = "average_running_cadence")
    private Integer averageRunningCadence;

    @Column(name = "maximum_running_cadence")
    private Integer maximumRunningCadence;
    
    @Column(name = "average_temperature")
    private Integer averageTemperature;

    @Column(name = "minimum_temperature")
    private Integer minimumTemperature;

    @Column(name = "maximum_temperature")
    private Integer maximumTemperature;

    @Column(name = "total_training_effect")
    private Float totalTrainingEffect;

    @Column(name = "total_anaerobic_training_effect")
    private Float totalAnaerobicTrainingEffect;

    @Column(name = "total_calories")
    private Integer totalCalories;
    
    @Column(name = "metabolic_calories")
    private Integer metabolicCalories;

    @OneToMany(mappedBy = "activity", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ActivityRecord> records = new ArrayList<>();

    @OneToMany(mappedBy = "activity", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("lapIndex ASC")
    private List<ActivityLap> laps = new ArrayList<>();

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getFitFileHash() {
        return fitFileHash;
    }
    public void setFitFileHash(String fitFileHash) {
        this.fitFileHash = fitFileHash;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public Instant getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
    public Instant getUpdatedAt() {
        return updatedAt;
    }
    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
    public Instant getDate() {
        return date;
    }
    public void setDate(Instant date) {
        this.date = date;
    }
    public Float getDistance() {
        return distance;
    }
    public void setDistance(Float distance) {
        this.distance = distance;
    }
    public Duration getDuration() {
        return duration;
    }
    public void setDuration(Duration duration) {
        this.duration = duration;
    }
    public Duration getAveragePace() {
        return averagePace;
    }
    public void setAveragePace(Duration averagePace) {
        this.averagePace = averagePace;
    }
    public Duration getTimerDuration() {
        return timerDuration;
    }
    public void setTimerDuration(Duration timerDuration) {
        this.timerDuration = timerDuration;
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
    public Integer getAverageRunningCadence() {
        return averageRunningCadence;
    }
    public void setAverageRunningCadence(Integer averageRunningCadence) {
        this.averageRunningCadence = averageRunningCadence;
    }
    public Integer getMaximumRunningCadence() {
        return maximumRunningCadence;
    }
    public void setMaximumRunningCadence(Integer maximumRunningCadence) {
        this.maximumRunningCadence = maximumRunningCadence;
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
    public Float getTotalTrainingEffect() {
        return totalTrainingEffect;
    }
    public void setTotalTrainingEffect(Float totalTrainingEffect) {
        this.totalTrainingEffect = totalTrainingEffect;
    }
    public Float getTotalAnaerobicTrainingEffect() {
        return totalAnaerobicTrainingEffect;
    }
    public void setTotalAnaerobicTrainingEffect(Float totalAnaerobicTrainingEffect) {
        this.totalAnaerobicTrainingEffect = totalAnaerobicTrainingEffect;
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
    public List<ActivityRecord> getRecords() {
        return records;
    }
    public void addRecord(ActivityRecord record) {
        records.add(record);
        record.setActivity(this);
    }
    public void replaceRecords(List<ActivityRecord> newRecords) {
        records.clear();
        newRecords.forEach(this::addRecord);
    }
    public List<ActivityLap> getLaps() {
        return laps;
    }
    public void addLap(ActivityLap lap) {
        laps.add(lap);
        lap.setActivity(this);
    }
    public void clearLaps() {
        laps.clear();
    }
}
