package com.trackerapp.plugin.inkbird;

import com.trackerapp.plugin.DevicePlugin;
import com.trackerapp.plugin.DeviceReading;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Device plugin for Inkbird ISC-028BW Bluetooth BBQ Thermometer.
 *
 * <p>Data ingestion strategy: Local Home Assistant integration or Tuya Cloud SDK.
 * Reads temperature from up to 6 probe channels.
 *
 * <p>Supported metrics:
 * <ul>
 *   <li>Probe temperatures (°C) - channels 1-6</li>
 *   <li>Ambient temperature (°C)</li>
 *   <li>Target temperature alarm thresholds</li>
 * </ul>
 *
 * <p>Integration options (configurable via application.yml):
 * <ul>
 *   <li>{@code trackerapp.inkbird.source=home-assistant}: Uses HA REST API</li>
 *   <li>{@code trackerapp.inkbird.source=tuya}: Uses Tuya Cloud SDK</li>
 * </ul>
 */
@Component
public class InkbirdISC028BWPlugin implements DevicePlugin {

    private static final Logger log = Logger.getLogger(InkbirdISC028BWPlugin.class.getName());
    private static final String DEVICE_ID = "INKBIRD_ISC028BW";

    @Value("${trackerapp.inkbird.source:home-assistant}")
    private String dataSource;

    @Value("${trackerapp.inkbird.ha-url:http://homeassistant.local:8123}")
    private String haBaseUrl;

    @Value("${trackerapp.inkbird.ha-token:}")
    private String haToken;

    @Value("${trackerapp.inkbird.probe-count:2}")
    private int probeCount;

    private final RestTemplate restTemplate;

    public InkbirdISC028BWPlugin(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public String getDeviceId() {
        return DEVICE_ID;
    }

    @Override
    public String getDeviceName() {
        return "Inkbird ISC-028BW BBQ Thermometer";
    }

    @Override
    public List<DeviceReading> fetchReadings() {
        return switch (dataSource) {
            case "home-assistant" -> fetchFromHomeAssistant();
            case "tuya" -> fetchFromTuya();
            default -> {
                log.warning("Unknown Inkbird data source: " + dataSource);
                yield List.of();
            }
        };
    }

    @Override
    public boolean isAvailable() {
        return !haToken.isBlank() || "tuya".equals(dataSource);
    }

    private List<DeviceReading> fetchFromHomeAssistant() {
        log.info("Fetching Inkbird data from Home Assistant at " + haBaseUrl);
        // In production, query HA REST API: GET /api/states/sensor.inkbird_probe_1
        // For each configured probe channel
        return List.of();
    }

    private List<DeviceReading> fetchFromTuya() {
        log.info("Fetching Inkbird data from Tuya Cloud");
        // In production, use Tuya Cloud SDK to fetch device status
        return List.of();
    }

    /**
     * Create a temperature reading for a specific probe.
     *
     * @param probeIndex 1-based probe channel index
     * @param tempCelsius temperature in Celsius
     * @return DeviceReading for the probe
     */
    public DeviceReading createProbeReading(int probeIndex, double tempCelsius) {
        return new DeviceReading(
            DEVICE_ID,
            Instant.now(),
            "TEMPERATURE_PROBE_" + probeIndex,
            tempCelsius,
            "°C",
            Map.of(
                "probe", String.valueOf(probeIndex),
                "source", dataSource
            )
        );
    }
}
