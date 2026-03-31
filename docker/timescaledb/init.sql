-- TrackerApp TimescaleDB Initialization
-- Creates hypertables for time-series health and temperature data

-- Enable TimescaleDB extension
CREATE EXTENSION IF NOT EXISTS timescaledb CASCADE;

-- Create separate database for Keycloak
CREATE DATABASE keycloakdb;

-- ─── Health Readings Hypertable ───────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS health_readings (
    id          BIGSERIAL,
    time        TIMESTAMPTZ NOT NULL,
    user_id     TEXT        NOT NULL,
    device_id   TEXT        NOT NULL,
    metric_type TEXT        NOT NULL,
    value       DOUBLE PRECISION NOT NULL,
    unit        TEXT,
    PRIMARY KEY (id, time)
);

-- Convert to TimescaleDB hypertable (partition by time, 1-day chunks)
SELECT create_hypertable(
    'health_readings',
    'time',
    chunk_time_interval => INTERVAL '1 day',
    if_not_exists => TRUE
);

-- Indexes for common query patterns
CREATE INDEX IF NOT EXISTS idx_health_readings_user_time
    ON health_readings (user_id, time DESC);

CREATE INDEX IF NOT EXISTS idx_health_readings_metric
    ON health_readings (user_id, metric_type, time DESC);

-- ─── Temperature Readings Hypertable ─────────────────────────────────────────
CREATE TABLE IF NOT EXISTS temperature_readings (
    id                    BIGSERIAL,
    time                  TIMESTAMPTZ      NOT NULL,
    session_id            TEXT             NOT NULL,
    device_id             TEXT             NOT NULL,
    probe_index           INTEGER          NOT NULL DEFAULT 1,
    temperature_celsius   DOUBLE PRECISION NOT NULL,
    target_temp_celsius   DOUBLE PRECISION,
    PRIMARY KEY (id, time)
);

-- Convert to TimescaleDB hypertable (partition by time, 6-hour chunks for BBQ sessions)
SELECT create_hypertable(
    'temperature_readings',
    'time',
    chunk_time_interval => INTERVAL '6 hours',
    if_not_exists => TRUE
);

CREATE INDEX IF NOT EXISTS idx_temp_readings_session_time
    ON temperature_readings (session_id, time DESC);

CREATE INDEX IF NOT EXISTS idx_temp_readings_probe
    ON temperature_readings (session_id, probe_index, time ASC);

-- ─── TimescaleDB Compression Policies ────────────────────────────────────────
-- Compress health readings older than 7 days
SELECT add_compression_policy(
    'health_readings',
    INTERVAL '7 days',
    if_not_exists => TRUE
);

-- Compress temperature readings older than 24 hours
SELECT add_compression_policy(
    'temperature_readings',
    INTERVAL '24 hours',
    if_not_exists => TRUE
);

-- ─── Continuous Aggregate: Hourly Heart Rate Summary ─────────────────────────
CREATE MATERIALIZED VIEW IF NOT EXISTS health_readings_hourly
WITH (timescaledb.continuous) AS
SELECT
    time_bucket('1 hour', time) AS bucket,
    user_id,
    metric_type,
    AVG(value)   AS avg_value,
    MIN(value)   AS min_value,
    MAX(value)   AS max_value,
    COUNT(*)     AS reading_count
FROM health_readings
GROUP BY bucket, user_id, metric_type
WITH NO DATA;

SELECT add_continuous_aggregate_policy(
    'health_readings_hourly',
    start_offset => INTERVAL '2 hours',
    end_offset   => INTERVAL '1 hour',
    schedule_interval => INTERVAL '1 hour',
    if_not_exists => TRUE
);
