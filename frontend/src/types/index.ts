/**
 * Shared TypeScript types for TrackerApp
 */

export type Language = 'en' | 'et';

export type MetricType =
  | 'HEART_RATE'
  | 'HRV'
  | 'SPO2'
  | 'STEPS'
  | 'STRESS'
  | 'TEMPERATURE_PROBE_1'
  | 'TEMPERATURE_PROBE_2'
  | 'TEMPERATURE_PROBE_3'
  | 'TEMPERATURE_PROBE_4'
  | 'TEMPERATURE_PROBE_5'
  | 'TEMPERATURE_PROBE_6';

export interface HealthReading {
  id: number;
  time: string;
  userId: string;
  deviceId: string;
  metricType: MetricType;
  value: number;
  unit: string;
}

export interface TemperatureReading {
  id: number;
  time: string;
  sessionId: string;
  deviceId: string;
  probeIndex: number;
  temperatureCelsius: number;
  targetTempCelsius: number | null;
}

export type InsightSeverity = 'INFO' | 'WARNING' | 'ALERT';

export interface AiInsight {
  scenarioId: string;
  severity: InsightSeverity;
  message: string;
  suggestion: string | null;
  timestamp: string;
}

export interface DeviceReadingPayload {
  metricType: MetricType;
  value: number;
  unit: string;
}

export interface TemperatureReadingPayload {
  probeIndex: number;
  temperatureCelsius: number;
}
