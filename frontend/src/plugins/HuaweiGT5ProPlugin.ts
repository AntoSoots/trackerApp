import { DevicePlugin, DeviceReading } from './DevicePlugin';

/**
 * Frontend plugin for HUAWEI Watch GT5 Pro.
 *
 * Reads health metrics via:
 * - Android: Google Health Connect API (expo-health-connect or direct HealthConnect API)
 * - iOS: Apple HealthKit (expo-health or react-native-health)
 *
 * The plugin abstracts the platform differences and returns unified DeviceReading objects.
 */
export class HuaweiGT5ProPlugin implements DevicePlugin {
  readonly deviceId = 'HUAWEI_GT5_PRO';
  readonly deviceName = 'HUAWEI Watch GT5 Pro';

  async isAvailable(): Promise<boolean> {
    // In production: check if Health Connect / HealthKit is available
    // import { Platform } from 'react-native';
    // Platform.OS === 'android' → check Health Connect SDK
    // Platform.OS === 'ios' → check HealthKit availability
    return true;
  }

  async fetchReadings(): Promise<DeviceReading[]> {
    // In production:
    // Android: query HealthConnectClient for HeartRateRecord, HrvRecord, etc.
    // iOS: query HKHealthStore for HKQuantityTypeIdentifierHeartRate, etc.
    //
    // Example (Android Health Connect):
    // const client = getHealthConnectClient();
    // const result = await client.readRecords('HeartRate', { timeRange });
    // return result.records.map(r => ({...}));
    //
    // Return mock data for development
    return [
      {
        deviceId: this.deviceId,
        timestamp: new Date().toISOString(),
        type: 'HEART_RATE',
        value: 72,
        unit: 'bpm',
        metadata: { source: 'health_connect' },
      },
      {
        deviceId: this.deviceId,
        timestamp: new Date().toISOString(),
        type: 'HRV',
        value: 45,
        unit: 'ms',
        metadata: { source: 'health_connect' },
      },
    ];
  }
}
