package com.trackerapp.service;

import com.trackerapp.ai.AiInsight;
import com.trackerapp.ai.ReasoningEngine;
import com.trackerapp.model.HealthReading;
import com.trackerapp.model.TemperatureReading;
import com.trackerapp.plugin.DevicePlugin;
import com.trackerapp.plugin.DevicePluginRegistry;
import com.trackerapp.plugin.DeviceReading;
import com.trackerapp.repository.HealthReadingRepository;
import com.trackerapp.repository.TemperatureReadingRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Orchestrates data ingestion from all registered device plugins.
 * Polls available plugins and routes readings through the Reasoning Engine.
 */
@Service
public class DataIngestionService {

    private static final Logger log = Logger.getLogger(DataIngestionService.class.getName());

    private final DevicePluginRegistry pluginRegistry;
    private final List<ReasoningEngine> reasoningEngines;
    private final HealthReadingRepository healthRepo;
    private final TemperatureReadingRepository tempRepo;
    private final AlertService alertService;

    public DataIngestionService(
        DevicePluginRegistry pluginRegistry,
        List<ReasoningEngine> reasoningEngines,
        HealthReadingRepository healthRepo,
        TemperatureReadingRepository tempRepo,
        AlertService alertService
    ) {
        this.pluginRegistry = pluginRegistry;
        this.reasoningEngines = reasoningEngines;
        this.healthRepo = healthRepo;
        this.tempRepo = tempRepo;
        this.alertService = alertService;
    }

    /**
     * Scheduled polling of all available device plugins every 5 minutes.
     */
    @Scheduled(fixedDelayString = "${trackerapp.polling.interval-ms:300000}")
    @Transactional
    public void pollDevices() {
        pluginRegistry.getAvailablePlugins().forEach(this::processPlugin);
    }

    private void processPlugin(DevicePlugin plugin) {
        log.info("Polling plugin: " + plugin.getDeviceName());
        List<DeviceReading> readings = plugin.fetchReadings();
        readings.forEach(this::processReading);
    }

    @Transactional
    public void processReading(DeviceReading reading) {
        persistReading(reading);
        runReasoningEngines(reading);
    }

    private void persistReading(DeviceReading reading) {
        if (reading.type().startsWith("TEMPERATURE")) {
            var entity = new TemperatureReading();
            entity.setTime(reading.timestamp());
            entity.setDeviceId(reading.deviceId());
            entity.setSessionId(reading.metadata().getOrDefault("sessionId", "default"));
            String probeStr = reading.metadata().getOrDefault("probe", "1");
            int probeIndex;
            try {
                probeIndex = Integer.parseInt(probeStr);
            } catch (NumberFormatException e) {
                log.warning("Invalid probe index value '" + probeStr + "', defaulting to 1");
                probeIndex = 1;
            }
            entity.setProbeIndex(probeIndex);
            entity.setTemperatureCelsius(reading.value());
            tempRepo.save(entity);
        } else {
            var entity = new HealthReading();
            entity.setTime(reading.timestamp());
            entity.setDeviceId(reading.deviceId());
            entity.setUserId(reading.metadata().getOrDefault("userId", "unknown"));
            entity.setMetricType(reading.type());
            entity.setValue(reading.value());
            entity.setUnit(reading.unit());
            healthRepo.save(entity);
        }
    }

    private void runReasoningEngines(DeviceReading reading) {
        reasoningEngines.stream()
            .filter(engine -> engine.supports(reading))
            .forEach(engine -> {
                Optional<AiInsight> insight = engine.analyze(List.of(reading), "en");
                insight.ifPresent(alertService::sendAlert);
            });
    }
}
