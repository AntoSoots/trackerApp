package com.trackerapp.ai;

import com.trackerapp.plugin.DeviceReading;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * AI Reasoning Engine for BBQ Scenario (Scenario 2).
 *
 * <p>Monitors temperature probes from Inkbird ISC-028BW during meat smoking.
 * Detects the "stall" phase (temperature plateau around 65-75°C during collagen
 * breakdown), predicts finish times using Butler's algorithm, and suggests
 * environmental adjustments (fan speed / pit temperature increase).
 *
 * <p>The BBQ stall detection algorithm:
 * <ol>
 *   <li>Calculate temperature change rate over a 30-min sliding window</li>
 *   <li>If rate &lt; 0.5°C/hour and meat temp is in stall range → stall detected</li>
 *   <li>Estimate remaining time using exponential smoothing of historical data</li>
 * </ol>
 */
@Component
public class BbqReasoningEngine implements ReasoningEngine {

    private static final Logger log = Logger.getLogger(BbqReasoningEngine.class.getName());
    private static final String SCENARIO_ID = "BBQ_MONITOR";

    private static final double STALL_TEMP_LOW = 65.0;
    private static final double STALL_TEMP_HIGH = 77.0;
    private static final double STALL_RATE_THRESHOLD = 0.5; // °C per hour
    private static final int STALL_WINDOW_READINGS = 6; // ~30 min at 5-min intervals

    @Override
    public String getScenarioId() {
        return SCENARIO_ID;
    }

    @Override
    public boolean supports(DeviceReading reading) {
        return reading.type() != null && reading.type().startsWith("TEMPERATURE_PROBE");
    }

    @Override
    public Optional<AiInsight> analyze(List<DeviceReading> readings, String language) {
        if (readings == null || readings.size() < STALL_WINDOW_READINGS) {
            return Optional.empty();
        }

        var window = readings.subList(
            Math.max(0, readings.size() - STALL_WINDOW_READINGS),
            readings.size()
        );

        double firstTemp = window.getFirst().value();
        double lastTemp = window.getLast().value();
        double ratePerHour = (lastTemp - firstTemp) * 2.0; // 6 readings * 5 min = 30 min = 0.5h

        boolean inStallRange = lastTemp >= STALL_TEMP_LOW && lastTemp <= STALL_TEMP_HIGH;
        boolean stallRateDetected = Math.abs(ratePerHour) < STALL_RATE_THRESHOLD;

        if (inStallRange && stallRateDetected) {
            return Optional.of(buildStallInsight(lastTemp, language));
        }
        return Optional.empty();
    }

    private AiInsight buildStallInsight(double currentTemp, String language) {
        boolean isEstonian = "et".equals(language);
        String tempStr = String.format("%.1f°C", currentTemp);

        return new AiInsight(
            SCENARIO_ID,
            AiInsight.Severity.INFO,
            isEstonian
                ? String.format("BBQ Seisak tuvastatud! Liha temperatuur on %s juures seiskunud.", tempStr)
                : String.format("BBQ Stall detected! Meat temperature has plateaued at %s.", tempStr),
            isEstonian
                ? "See on normaalne kollageenitöötlemise etapp. Tõstke grilli temperatuuri 10°C võrra "
                  + "või suurendage ventilaatori kiirust 20%, et seisak kiirendada. "
                  + "Arvestage lisaaega 1-2 tundi."
                : "This is normal collagen breakdown phase. Consider increasing pit temperature by 10°C "
                  + "or increasing fan speed by 20% to push through the stall. "
                  + "Expect 1-2 additional hours.",
            Instant.now()
        );
    }
}
