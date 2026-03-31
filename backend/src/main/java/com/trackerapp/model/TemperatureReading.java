package com.trackerapp.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

/**
 * JPA entity for BBQ temperature readings stored in TimescaleDB hypertable.
 */
@Entity
@Table(name = "temperature_readings",
       indexes = @Index(name = "idx_temp_readings_session_time", columnList = "session_id, time DESC"))
public class TemperatureReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "time", nullable = false)
    private Instant time;

    @NotNull
    @Column(name = "session_id", nullable = false)
    private String sessionId;

    @NotNull
    @Column(name = "device_id", nullable = false)
    private String deviceId;

    @Column(name = "probe_index", nullable = false)
    private int probeIndex;

    @Column(name = "temperature_celsius", nullable = false)
    private double temperatureCelsius;

    @Column(name = "target_temp_celsius")
    private Double targetTempCelsius;

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Instant getTime() { return time; }
    public void setTime(Instant time) { this.time = time; }
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
    public int getProbeIndex() { return probeIndex; }
    public void setProbeIndex(int probeIndex) { this.probeIndex = probeIndex; }
    public double getTemperatureCelsius() { return temperatureCelsius; }
    public void setTemperatureCelsius(double temperatureCelsius) { this.temperatureCelsius = temperatureCelsius; }
    public Double getTargetTempCelsius() { return targetTempCelsius; }
    public void setTargetTempCelsius(Double targetTempCelsius) { this.targetTempCelsius = targetTempCelsius; }
}
