package com.trackerapp.ai;

import com.trackerapp.plugin.DeviceReading;
import java.util.List;
import java.util.Optional;

/**
 * Core interface for the AI Reasoning Engine.
 *
 * <p>Implementations analyze real-time data streams for anomalies and
 * generate contextual, language-aware recommendations.
 *
 * <p>To add a new reasoning scenario, implement this interface and
 * annotate with {@code @Component}.
 */
public interface ReasoningEngine {

    /**
     * Unique identifier for this reasoning scenario.
     */
    String getScenarioId();

    /**
     * Check whether this engine handles the given reading type.
     */
    boolean supports(DeviceReading reading);

    /**
     * Analyze a batch of readings and return an insight if an anomaly is detected.
     *
     * @param readings  recent readings (newest last)
     * @param language  ISO 639-1 language code ("et" or "en")
     * @return optional insight message; empty if no anomaly detected
     */
    Optional<AiInsight> analyze(List<DeviceReading> readings, String language);
}
