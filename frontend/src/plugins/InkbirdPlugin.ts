import { DevicePlugin, DeviceReading } from './DevicePlugin';

/**
 * Frontend plugin for Inkbird ISC-028BW BBQ Thermometer.
 *
 * In production, this plugin fetches data from the backend API
 * which aggregates data from Home Assistant or Tuya Cloud.
 * The frontend displays real-time probe temperatures.
 */
export class InkbirdPlugin implements DevicePlugin {
  readonly deviceId = 'INKBIRD_ISC028BW';
  readonly deviceName = 'Inkbird ISC-028BW BBQ Thermometer';

  private readonly backendUrl: string;

  constructor(backendUrl: string) {
    this.backendUrl = backendUrl;
  }

  async isAvailable(): Promise<boolean> {
    // Check if backend has Inkbird data available
    return true;
  }

  async fetchReadings(): Promise<DeviceReading[]> {
    // In production: GET /api/bbq/sessions/latest/readings from backend
    // Return mock data for development
    return [
      {
        deviceId: this.deviceId,
        timestamp: new Date().toISOString(),
        type: 'TEMPERATURE_PROBE_1',
        value: 68.5,
        unit: '°C',
        metadata: { probe: '1', source: 'home-assistant' },
      },
      {
        deviceId: this.deviceId,
        timestamp: new Date().toISOString(),
        type: 'TEMPERATURE_PROBE_2',
        value: 70.2,
        unit: '°C',
        metadata: { probe: '2', source: 'home-assistant' },
      },
    ];
  }
}
