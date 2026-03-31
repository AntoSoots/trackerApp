package com.trackerapp.controller;

import com.trackerapp.ai.AiInsight;
import com.trackerapp.ai.ReasoningEngine;
import com.trackerapp.model.HealthReading;
import com.trackerapp.plugin.DeviceReading;
import com.trackerapp.plugin.huawei.HuaweiGT5ProPlugin;
import com.trackerapp.repository.HealthReadingRepository;
import com.trackerapp.service.DataIngestionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * REST API for health data from HUAWEI GT5 Pro via Health Connect / HealthKit.
 *
 * <p>Base path: /api/health
 */
@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final HuaweiGT5ProPlugin huaweiPlugin;
    private final DataIngestionService ingestionService;
    private final HealthReadingRepository healthRepo;
    private final List<ReasoningEngine> reasoningEngines;

    public HealthController(
        HuaweiGT5ProPlugin huaweiPlugin,
        DataIngestionService ingestionService,
        HealthReadingRepository healthRepo,
        List<ReasoningEngine> reasoningEngines
    ) {
        this.huaweiPlugin = huaweiPlugin;
        this.ingestionService = ingestionService;
        this.healthRepo = healthRepo;
        this.reasoningEngines = reasoningEngines;
    }

    /**
     * POST /api/health/readings
     * Ingest a health reading from the mobile app (Health Connect / HealthKit).
     */
    @PostMapping("/readings")
    public ResponseEntity<Map<String, String>> ingestReading(
        @AuthenticationPrincipal Jwt jwt,
        @RequestBody @Valid HealthReadingRequest request
    ) {
        String userId = jwt.getSubject();
        DeviceReading reading = huaweiPlugin.createReading(
            request.metricType(),
            request.value(),
            request.unit()
        );
        ingestionService.processReading(reading);
        return ResponseEntity.ok(Map.of("status", "accepted", "userId", userId));
    }

    /**
     * GET /api/health/readings?metric=HEART_RATE
     * Retrieve recent health readings for the authenticated user.
     */
    @GetMapping("/readings")
    public ResponseEntity<List<HealthReading>> getReadings(
        @AuthenticationPrincipal Jwt jwt,
        @RequestParam(defaultValue = "HEART_RATE") String metric
    ) {
        String userId = jwt.getSubject();
        Instant since = Instant.now().minus(24, ChronoUnit.HOURS);
        return ResponseEntity.ok(
            healthRepo.findRecentReadings(userId, metric, since)
        );
    }

    /**
     * GET /api/health/insights?metric=HEART_RATE&lang=et
     * Run AI analysis on recent readings and return insights.
     */
    @GetMapping("/insights")
    public ResponseEntity<List<AiInsight>> getInsights(
        @AuthenticationPrincipal Jwt jwt,
        @RequestParam(defaultValue = "HEART_RATE") String metric,
        @RequestParam(defaultValue = "en") String lang
    ) {
        String userId = jwt.getSubject();
        Instant since = Instant.now().minus(1, ChronoUnit.HOURS);
        List<HealthReading> recentReadings = healthRepo.findRecentReadings(userId, metric, since);

        List<DeviceReading> deviceReadings = recentReadings.stream()
            .map(r -> new DeviceReading(
                r.getDeviceId(), r.getTime(), r.getMetricType(),
                r.getValue(), r.getUnit(), Map.of("userId", userId)))
            .toList();

        List<AiInsight> insights = reasoningEngines.stream()
            .filter(e -> deviceReadings.stream().anyMatch(e::supports))
            .map(e -> e.analyze(deviceReadings, lang))
            .filter(Optional::isPresent)
            .map(Optional::get)
            .toList();

        return ResponseEntity.ok(insights);
    }

    public record HealthReadingRequest(
        @NotNull String metricType,
        double value,
        @NotNull String unit
    ) {}
}
