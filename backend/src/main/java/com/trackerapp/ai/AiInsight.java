package com.trackerapp.ai;

import java.time.Instant;

/**
 * Represents an AI-generated insight or alert from the Reasoning Engine.
 *
 * @param scenarioId   which reasoning engine produced this insight
 * @param severity     severity level: INFO, WARNING, ALERT
 * @param message      human-readable message in the requested language
 * @param suggestion   actionable suggestion (may be null for INFO)
 * @param timestamp    when the insight was generated
 */
public record AiInsight(
    String scenarioId,
    Severity severity,
    String message,
    String suggestion,
    Instant timestamp
) {
    public enum Severity { INFO, WARNING, ALERT }
}
