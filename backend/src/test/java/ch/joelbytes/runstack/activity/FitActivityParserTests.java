package ch.joelbytes.runstack.activity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.garmin.fit.DateTime;
import com.garmin.fit.LapMesg;
import com.garmin.fit.RecordMesg;
import com.garmin.fit.SessionMesg;
import com.garmin.fit.Sport;

class FitActivityParserTests {

    @Test
    void mapsSessionSummaryToActivity() {
        SessionMesg session = new SessionMesg();
        session.setStartTime(DateTime.from(Instant.parse("2026-11-17T07:30:00Z")));
        session.setSport(Sport.RUNNING);
        session.setTotalDistance(10_000F);
        session.setTotalElapsedTime(3_000F);
        session.setTotalTimerTime(2_950F);
        session.setTotalStrides(9_800L);
        session.setEnhancedAvgSpeed(3.4F);
        session.setEnhancedMaxSpeed(5.2F);
        session.setAvgGradeAdjustedSpeed(3.3F);
        session.setAvgPower(250);
        session.setMaxPower(410);
        session.setNormalizedPower(265);
        session.setTotalAscent(120);
        session.setTotalDescent(115);
        session.setAvgVerticalOscillation(8.2F);
        session.setAvgStanceTime(245F);
        session.setAvgVerticalRatio(8.5F);
        session.setAvgStepLength(1.1F);
        session.setAvgHeartRate((short) 150);
        session.setMaxHeartRate((short) 175);
        session.setAvgRunningCadence((short) 86);
        session.setMaxRunningCadence((short) 190);
        session.setAvgTemperature((byte) 18);
        session.setMinTemperature((byte) 14);
        session.setMaxTemperature((byte) 21);
        session.setTotalTrainingEffect(3.2F);
        session.setTotalAnaerobicTrainingEffect(1.4F);
        session.setTotalCalories(720);
        session.setMetabolicCalories(680);

        Activity result = new FitActivityParser().fromSession(session);

        assertThat(result.getName()).isEqualTo("Garmin running");
        assertThat(result.getDate()).isEqualTo(Instant.parse("2026-11-17T07:30:00Z"));
        assertThat(result.getDistance()).isEqualTo(10_000F);
        assertThat(result.getDuration()).isEqualTo(Duration.ofMinutes(50));
        assertThat(result.getAveragePace()).isEqualTo(Duration.ofMinutes(5));
        assertThat(result.getTimerDuration()).isEqualTo(Duration.ofSeconds(2_950));
        assertThat(result.getTotalStrides()).isEqualTo(9_800L);
        assertThat(result.getEnhancedAverageSpeed()).isEqualTo(3.4F);
        assertThat(result.getEnhancedMaximumSpeed()).isEqualTo(5.2F);
        assertThat(result.getAverageGradeAdjustedSpeed()).isEqualTo(3.3F);
        assertThat(result.getAveragePower()).isEqualTo(250);
        assertThat(result.getMaximumPower()).isEqualTo(410);
        assertThat(result.getNormalizedPower()).isEqualTo(265);
        assertThat(result.getTotalAscent()).isEqualTo(120);
        assertThat(result.getTotalDescent()).isEqualTo(115);
        assertThat(result.getAverageVerticalOscillation()).isEqualTo(8.2F);
        assertThat(result.getAverageStanceTime()).isEqualTo(245F);
        assertThat(result.getAverageVerticalRatio()).isEqualTo(8.5F);
        assertThat(result.getAverageStepLength()).isEqualTo(1.1F);
        assertThat(result.getAverageHeartRate()).isEqualTo(150);
        assertThat(result.getMaximumHeartRate()).isEqualTo(175);
        assertThat(result.getAverageRunningCadence()).isEqualTo(86);
        assertThat(result.getMaximumRunningCadence()).isEqualTo(190);
        assertThat(result.getAverageTemperature()).isEqualTo(18);
        assertThat(result.getMinimumTemperature()).isEqualTo(14);
        assertThat(result.getMaximumTemperature()).isEqualTo(21);
        assertThat(result.getTotalTrainingEffect()).isEqualTo(3.2F);
        assertThat(result.getTotalAnaerobicTrainingEffect()).isEqualTo(1.4F);
        assertThat(result.getTotalCalories()).isEqualTo(720);
        assertThat(result.getMetabolicCalories()).isEqualTo(680);
    }

    @Test
    void mapsRecordedSample() {
        RecordMesg message = new RecordMesg();
        message.setTimestamp(DateTime.from(Instant.parse("2026-11-17T07:30:01Z")));
        message.setPositionLat(536_870_912);
        message.setPositionLong(1_073_741_824);
        message.setEnhancedAltitude(512.5F);
        message.setHeartRate((short) 154);
        message.setEnhancedSpeed(3.5F);
        message.setDistance(125.4F);
        message.setCadence((short) 86);
        message.setPower(275);
        message.setTemperature((byte) 18);
        message.setVerticalOscillation(82F);
        message.setStanceTime(242.5F);
        message.setVerticalRatio(8.5F);
        message.setStepLength(1.1F);

        ActivityRecord result = new FitActivityParser().fromRecord(message);

        assertThat(result.getRecordedAt()).isEqualTo(Instant.parse("2026-11-17T07:30:01Z"));
        assertThat(result.getLatitude()).isEqualTo(45D);
        assertThat(result.getLongitude()).isEqualTo(90D);
        assertThat(result.getAltitude()).isCloseTo(512.5F, within(0.11F));
        assertThat(result.getHeartRate()).isEqualTo(154);
        assertThat(result.getSpeed()).isEqualTo(3.5F);
        assertThat(result.getDistance()).isEqualTo(125.4F);
        assertThat(result.getCadence()).isEqualTo(86);
        assertThat(result.getPower()).isEqualTo(275);
        assertThat(result.getTemperature()).isEqualTo(18);
        assertThat(result.getVerticalOscillation()).isEqualTo(82F);
        assertThat(result.getGroundContactTimeMs()).isEqualTo(242.5F);
        assertThat(result.getVerticalRatio()).isEqualTo(8.5F);
        assertThat(result.getStepLength()).isEqualTo(1.1F);
    }

    @Test
    void mapsOnlyEnhancedAltitude() {
        RecordMesg message = new RecordMesg();
        message.setAltitude(500F);
        message.setEnhancedAltitude(512.5F);

        ActivityRecord result = new FitActivityParser().fromRecord(message);

        assertThat(result.getAltitude()).isCloseTo(512.5F, within(0.11F));
    }

    @Test
    void doesNotMapLegacyAltitude() {
        RecordMesg message = new RecordMesg();
        message.setAltitude(500F);

        ActivityRecord result = new FitActivityParser().fromRecord(message);

        assertThat(result.getAltitude()).isNull();
    }

    @Test
    void mapsLapSummary() {
        LapMesg message = new LapMesg();
        message.setMessageIndex(2);
        message.setStartTime(DateTime.from(Instant.parse("2026-11-17T07:40:00Z")));
        message.setTotalElapsedTime(310F);
        message.setTotalTimerTime(300F);
        message.setTotalDistance(1_000F);
        message.setTotalCycles(980L);
        message.setTotalStrides(980L);
        message.setEnhancedAvgSpeed(3.333F);
        message.setEnhancedMaxSpeed(4.5F);
        message.setAvgGradeAdjustedSpeed(3.2F);
        message.setAvgHeartRate((short) 150);
        message.setMaxHeartRate((short) 170);
        message.setAvgCadence((short) 85);
        message.setMaxCadence((short) 92);
        message.setAvgPower(260);
        message.setMaxPower(410);
        message.setNormalizedPower(280);
        message.setTotalCalories(75);
        message.setMetabolicCalories(70);
        message.setTotalAscent(20);
        message.setTotalDescent(15);
        message.setAvgVerticalOscillation(8.2F);
        message.setAvgStanceTime(245F);
        message.setAvgVerticalRatio(8.5F);
        message.setAvgStepLength(1.1F);
        message.setAvgTemperature((byte) 18);
        message.setMinTemperature((byte) 14);
        message.setMaxTemperature((byte) 21);
        message.setEnhancedAvgAltitude(500F);
        message.setEnhancedMinAltitude(490F);
        message.setEnhancedMaxAltitude(515F);

        ActivityLap result = new FitActivityParser().fromLap(message);

        assertThat(result.getLapIndex()).isEqualTo(2);
        assertThat(result.getStartedAt()).isEqualTo(Instant.parse("2026-11-17T07:40:00Z"));
        assertThat(result.getElapsedDuration()).isEqualTo(Duration.ofSeconds(310));
        assertThat(result.getTimerDuration()).isEqualTo(Duration.ofMinutes(5));
        assertThat(result.getDistance()).isEqualTo(1_000F);
        assertThat(result.getAveragePace()).isEqualTo(Duration.ofMinutes(5));
        assertThat(result.getEnhancedAverageSpeed()).isEqualTo(3.333F);
        assertThat(result.getEnhancedMaximumSpeed()).isEqualTo(4.5F);
        assertThat(result.getAverageGradeAdjustedSpeed()).isEqualTo(3.2F);
        assertThat(result.getAverageHeartRate()).isEqualTo(150);
        assertThat(result.getMaximumHeartRate()).isEqualTo(170);
        assertThat(result.getAverageCadence()).isEqualTo(85);
        assertThat(result.getMaximumCadence()).isEqualTo(92);
        assertThat(result.getAveragePower()).isEqualTo(260);
        assertThat(result.getMaximumPower()).isEqualTo(410);
        assertThat(result.getNormalizedPower()).isEqualTo(280);
        assertThat(result.getTotalCalories()).isEqualTo(75);
        assertThat(result.getMetabolicCalories()).isEqualTo(70);
        assertThat(result.getTotalAscent()).isEqualTo(20);
        assertThat(result.getTotalDescent()).isEqualTo(15);
        assertThat(result.getAverageVerticalOscillation()).isEqualTo(8.2F);
        assertThat(result.getAverageStanceTime()).isEqualTo(245F);
        assertThat(result.getAverageVerticalRatio()).isEqualTo(8.5F);
        assertThat(result.getAverageStepLength()).isEqualTo(1.1F);
        assertThat(result.getAverageTemperature()).isEqualTo(18);
        assertThat(result.getMinimumTemperature()).isEqualTo(14);
        assertThat(result.getMaximumTemperature()).isEqualTo(21);
        assertThat(result.getEnhancedAverageAltitude()).isEqualTo(500F);
        assertThat(result.getEnhancedMinimumAltitude()).isEqualTo(490F);
        assertThat(result.getEnhancedMaximumAltitude()).isEqualTo(515F);
    }
}
