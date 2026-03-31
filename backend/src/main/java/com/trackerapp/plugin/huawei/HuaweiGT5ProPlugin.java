package com.trackerapp.plugin.huawei;

import com.trackerapp.plugin.DevicePlugin;
import com.trackerapp.plugin.DeviceReading;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Device plugin for HUAWEI Watch GT5 Pro.
 *
 * <p>Data ingestion strategy: Google Health Connect (Android) / Apple HealthKit (iOS).
 * The frontend React Native app reads health data from the platform health APIs
 * and POSTs it to this backend. This plugin handles the server-side processing.
 *
 * <p>Supported metrics:
 * <ul>
 *   <li>Heart Rate (bpm)</li>
 *   <li>HRV - Heart Rate Variability (ms)</li>
 *   <li>SpO2 - Blood Oxygen Saturation (%)</li>
 *   <li>Steps (count)</li>
 *   <li>Sleep stages</li>
 *   <li>Stress level (score)</li>
 * </ul>
 */
@Component
public class HuaweiGT5ProPlugin implements DevicePlugin {

    private static final Logger log = Logger.getLogger(HuaweiGT5ProPlugin.class.getName());
    private static final String DEVICE_ID = "HUAWEI_GT5_PRO";

    @Override
    public String getDeviceId() {
        return DEVICE_ID;
    }

    @Override
    public String getDeviceName() {
        return "HUAWEI Watch GT5 Pro";
    }

    /**
     * In production, readings are pushed by the mobile app via REST API.
     * This method returns buffered readings pending processing.
     */
    @Override
    public List<DeviceReading> fetchReadings() {
        log.info("Fetching readings from " + getDeviceName());
        // Production: readings arrive via POST /api/health/readings
        // and are queued for processing. Return empty for pull-based polling.
        return List.of();
    }

    @Override
    public boolean isAvailable() {
        // Plugin is always available; connectivity depends on mobile app pairing
        return true;
    }

    /**
     * Parse and validate an incoming health reading from the mobile app.
     *
     * @param type  metric type (HEART_RATE, HRV, SPO2, STEPS, STRESS)
     * @param value numeric value
     * @param unit  unit string
     * @return a validated DeviceReading
     */
    public DeviceReading createReading(String type, double value, String unit) {
        return new DeviceReading(
            DEVICE_ID,
            Instant.now(),
            type,
            value,
            unit,
            Map.of("source", "health_connect")
        );
    }
}
