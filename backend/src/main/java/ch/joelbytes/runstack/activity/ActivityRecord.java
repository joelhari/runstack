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
@Table(name = "activity_record")
public class ActivityRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "activity_id", nullable = false)
    private Activity activity;

    @Column(name = "recorded_at")
    private Instant recordedAt;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    @Column(name = "altitude")
    private Float altitude;

    @Column(name = "heart_rate")
    private Integer heartRate;

    @Column(name = "speed")
    private Float speed;

    @Column(name = "distance")
    private Float distance;

    @JdbcTypeCode(SqlTypes.INTERVAL_SECOND)
    @Column(name = "pace_t", columnDefinition = "INTERVAL")
    private Duration paceT;

    @JdbcTypeCode(SqlTypes.INTERVAL_SECOND)
    @Column(name = "pace_d", columnDefinition = "INTERVAL")
    private Duration paceD;

    @Column(name = "cadence")
    private Integer cadence;

    @Column(name = "power")
    private Integer power;
    
    @Column(name = "temperature")
    private Integer temperature;

    @Column(name = "vertical_oscillation")
    private Float verticalOscillation;

    @Column(name = "ground_contact_time_ms")
    private Float groundContactTimeMs;

    @Column(name = "vertical_ratio")
    private Float verticalRatio;

    @Column(name = "step_length")
    private Float stepLength;

    public Long getId() {
        return id;
    }
    public Activity getActivity() {
        return activity;
    }
    public void setActivity(Activity activity) {
        this.activity = activity;
    }
    public Instant getRecordedAt() {
        return recordedAt;
    }
    public void setRecordedAt(Instant recordedAt) {
        this.recordedAt = recordedAt;
    }
    public Double getLatitude() {
        return latitude;
    }
    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }
    public Double getLongitude() {
        return longitude;
    }
    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }
    public Float getAltitude() {
        return altitude;
    }
    public void setAltitude(Float altitude) {
        this.altitude = altitude;
    }
    public Integer getHeartRate() {
        return heartRate;
    }
    public void setHeartRate(Integer heartRate) {
        this.heartRate = heartRate;
    }
    public Float getSpeed() {
        return speed;
    }
    public void setSpeed(Float speed) {
        this.speed = speed;
    }
    public Float getDistance() {
        return distance;
    }
    public void setDistance(Float distance) {
        this.distance = distance;
    }
    public Duration getPaceT() {
        return paceT;
    }
    public void setPaceT(Duration paceT) {
        this.paceT = paceT;
    }
    public Duration getPaceD() {
        return paceD;
    }
    public void setPaceD(Duration paceD) {
        this.paceD = paceD;
    }
    public Integer getCadence() {
        return cadence;
    }
    public void setCadence(Integer cadence) {
        this.cadence = cadence;
    }
    public Integer getPower() {
        return power;
    }
    public void setPower(Integer power) {
        this.power = power;
    }
    public Integer getTemperature() {
        return temperature;
    }
    public void setTemperature(Integer temperature) {
        this.temperature = temperature;
    }
    public Float getVerticalOscillation() {
        return verticalOscillation;
    }
    public void setVerticalOscillation(Float verticalOscillation) {
        this.verticalOscillation = verticalOscillation;
    }
    public Float getGroundContactTimeMs() {
        return groundContactTimeMs;
    }
    public void setGroundContactTimeMs(Float groundContactTimeMs) {
        this.groundContactTimeMs = groundContactTimeMs;
    }
    public Float getVerticalRatio() {
        return verticalRatio;
    }
    public void setVerticalRatio(Float verticalRatio) {
        this.verticalRatio = verticalRatio;
    }
    public Float getStepLength() {
        return stepLength;
    }
    public void setStepLength(Float stepLength) {
        this.stepLength = stepLength;
    }
}
