package com.trackerapp.controller;

import com.trackerapp.ai.AiInsight;
import com.trackerapp.ai.ReasoningEngine;
import com.trackerapp.model.TemperatureReading;
import com.trackerapp.plugin.DeviceReading;
import com.trackerapp.plugin.inkbird.InkbirdISC028BWPlugin;
import com.trackerapp.repository.TemperatureReadingRepository;
import com.trackerapp.service.DataIngestionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
 * REST API for BBQ temperature monitoring via Inkbird ISC-028BW.
 *
 * <p>Base path: /api/bbq
 */
@RestController
@RequestMapping("/api/bbq")
public class BbqController {

    private final InkbirdISC028BWPlugin inkbirdPlugin;
    private final DataIngestionService ingestionService;
    private final TemperatureReadingRepository tempRepo;
    private final List<ReasoningEngine> reasoningEngines;

    public BbqController(
        InkbirdISC028BWPlugin inkbirdPlugin,
        DataIngestionService ingestionService,
        TemperatureReadingRepository tempRepo,
        List<ReasoningEngine> reasoningEngines
    ) {
        this.inkbirdPlugin = inkbirdPlugin;
        this.ingestionService = ingestionService;
        this.tempRepo = tempRepo;
        this.reasoningEngines = reasoningEngines;
    }

    /**
     * POST /api/bbq/sessions/{sessionId}/readings
     * Ingest a temperature reading for a BBQ session.
     */
    @PostMapping("/sessions/{sessionId}/readings")
    public ResponseEntity<Map<String, String>> ingestTemperature(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable String sessionId,
        @RequestBody @Valid TemperatureReadingRequest request
    ) {
        DeviceReading reading = inkbirdPlugin.createProbeReading(
            request.probeIndex(), request.temperatureCelsius());
        ingestionService.processReading(reading);
        return ResponseEntity.ok(Map.of("status", "accepted", "sessionId", sessionId));
    }

    /**
     * GET /api/bbq/sessions/{sessionId}/readings?probe=1
     * Get temperature history for a probe in a BBQ session.
     */
    @GetMapping("/sessions/{sessionId}/readings")
    public ResponseEntity<List<TemperatureReading>> getReadings(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable String sessionId,
        @RequestParam(defaultValue = "1") int probe
    ) {
        return ResponseEntity.ok(
            tempRepo.findBySessionIdAndProbeIndexOrderByTimeAsc(sessionId, probe)
        );
    }

    /**
     * GET /api/bbq/sessions/{sessionId}/insights?lang=et
     * Run AI Stall Detection analysis on recent probe data.
     */
    @GetMapping("/sessions/{sessionId}/insights")
    public ResponseEntity<List<AiInsight>> getInsights(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable String sessionId,
        @RequestParam(defaultValue = "en") String lang
    ) {
        Instant since = Instant.now().minus(3, ChronoUnit.HOURS);
        List<TemperatureReading> recentReadings = tempRepo.findRecentBySession(sessionId, since);

        List<DeviceReading> deviceReadings = recentReadings.stream()
            .map(r -> new DeviceReading(
                r.getDeviceId(), r.getTime(),
                "TEMPERATURE_PROBE_" + r.getProbeIndex(),
                r.getTemperatureCelsius(), "°C",
                Map.of("probe", String.valueOf(r.getProbeIndex()),
                       "sessionId", r.getSessionId())))
            .toList();

        List<AiInsight> insights = reasoningEngines.stream()
            .filter(e -> deviceReadings.stream().anyMatch(e::supports))
            .map(e -> e.analyze(deviceReadings, lang))
            .filter(Optional::isPresent)
            .map(Optional::get)
            .toList();

        return ResponseEntity.ok(insights);
    }

    public record TemperatureReadingRequest(
        @Min(1) @Max(6) int probeIndex,
        double temperatureCelsius
    ) {}
}
