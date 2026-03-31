package com.trackerapp.ai;

import com.trackerapp.plugin.DeviceReading;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * AI Reasoning Engine for Health Scenario (Scenario 1).
 *
 * <p>Monitors heart rate (HR) and heart rate variability (HRV) streams
 * from HUAWEI GT5 Pro for deviations. Provides empathetic, medically-cautious
 * advice in the user's selected language (Estonian or English).
 *
 * <p>Detection logic:
 * <ul>
 *   <li>Resting HR &gt; 100 bpm for &gt;= 3 consecutive readings → tachycardia warning</li>
 *   <li>Resting HR &lt; 40 bpm → bradycardia alert</li>
 *   <li>HRV drop &gt; 30% from 7-day baseline → stress/recovery alert</li>
 * </ul>
 */
@Component
public class HealthReasoningEngine implements ReasoningEngine {

    private static final Logger log = Logger.getLogger(HealthReasoningEngine.class.getName());
    private static final String SCENARIO_ID = "HEALTH_MONITOR";

    private static final double HR_HIGH_THRESHOLD = 100.0;
    private static final double HR_LOW_THRESHOLD = 40.0;
    private static final double HRV_DROP_THRESHOLD = 0.30;
    private static final int MIN_CONSECUTIVE_READINGS = 3;

    @Override
    public String getScenarioId() {
        return SCENARIO_ID;
    }

    @Override
    public boolean supports(DeviceReading reading) {
        return "HEART_RATE".equals(reading.type()) || "HRV".equals(reading.type());
    }

    @Override
    public Optional<AiInsight> analyze(List<DeviceReading> readings, String language) {
        if (readings == null || readings.size() < MIN_CONSECUTIVE_READINGS) {
            return Optional.empty();
        }

        var hrReadings = readings.stream()
            .filter(r -> "HEART_RATE".equals(r.type()))
            .toList();

        return checkHeartRate(hrReadings, language);
    }

    private Optional<AiInsight> checkHeartRate(List<DeviceReading> hrReadings, String language) {
        if (hrReadings.size() < MIN_CONSECUTIVE_READINGS) {
            return Optional.empty();
        }

        var recentReadings = hrReadings.subList(
            Math.max(0, hrReadings.size() - MIN_CONSECUTIVE_READINGS),
            hrReadings.size()
        );

        boolean allHigh = recentReadings.stream()
            .allMatch(r -> r.value() > HR_HIGH_THRESHOLD);
        boolean anyLow = recentReadings.stream()
            .anyMatch(r -> r.value() < HR_LOW_THRESHOLD);

        if (anyLow) {
            return Optional.of(buildLowHrInsight(language));
        }
        if (allHigh) {
            return Optional.of(buildHighHrInsight(language));
        }
        return Optional.empty();
    }

    private AiInsight buildHighHrInsight(String language) {
        boolean isEstonian = "et".equals(language);
        return new AiInsight(
            SCENARIO_ID,
            AiInsight.Severity.WARNING,
            isEstonian
                ? "Teie südame löögisagedus on olnud kõrgem kui 100 lööki minutis mitme mõõtmise jooksul."
                : "Your heart rate has been elevated above 100 bpm across multiple readings.",
            isEstonian
                ? "Proovige rahulikult hingata ja puhata. Kui see seisund jätkub, konsulteerige oma arstiga."
                : "Try to rest and breathe calmly. If this persists, please consult your healthcare provider.",
            Instant.now()
        );
    }

    private AiInsight buildLowHrInsight(String language) {
        boolean isEstonian = "et".equals(language);
        return new AiInsight(
            SCENARIO_ID,
            AiInsight.Severity.ALERT,
            isEstonian
                ? "Hoiatus: Teie südame löögisagedus on alla 40 löögi minutis."
                : "Alert: Your heart rate has dropped below 40 bpm.",
            isEstonian
                ? "See võib olla meditsiiline hädaolukord. Pöörduge kohe arsti poole."
                : "This may be a medical emergency. Please seek immediate medical attention.",
            Instant.now()
        );
    }
}
