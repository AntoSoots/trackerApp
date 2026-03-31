/**
 * Frontend device plugin interface.
 * Mirrors the backend DevicePlugin contract.
 *
 * To add a new device: implement this interface and register it
 * in the plugin registry without modifying core app logic.
 */
export interface DeviceReading {
  deviceId: string;
  timestamp: string;
  type: string;
  value: number;
  unit: string;
  metadata: Record<string, string>;
}

export interface DevicePlugin {
  /** Unique identifier matching the backend plugin ID */
  deviceId: string;
  /** Human-readable device name */
  deviceName: string;
  /** Whether the device is currently accessible */
  isAvailable(): Promise<boolean>;
  /** Fetch latest readings from the device via platform APIs */
  fetchReadings(): Promise<DeviceReading[]>;
}
