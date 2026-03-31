package com.trackerapp.plugin;

import java.time.Instant;
import java.util.Map;

/**
 * Immutable value object representing a single reading from an IoT device.
 *
 * @param deviceId   the plugin device identifier
 * @param timestamp  when the reading was taken
 * @param type       reading type (e.g., "HEART_RATE", "TEMPERATURE")
 * @param value      numeric value
 * @param unit       unit of measurement (e.g., "bpm", "°C")
 * @param metadata   additional key-value metadata
 */
public record DeviceReading(
    String deviceId,
    Instant timestamp,
    String type,
    double value,
    String unit,
    Map<String, String> metadata
) {}
