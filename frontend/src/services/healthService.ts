import { api } from './api';
import { AiInsight, HealthReading, DeviceReadingPayload } from '../types';

export const healthService = {
  getReadings: (metric = 'HEART_RATE'): Promise<HealthReading[]> =>
    api.get<HealthReading[]>(`/api/health/readings?metric=${metric}`),

  ingestReading: (payload: DeviceReadingPayload): Promise<{ status: string }> =>
    api.post<{ status: string }>('/api/health/readings', payload),

  getInsights: (metric = 'HEART_RATE', lang = 'en'): Promise<AiInsight[]> =>
    api.get<AiInsight[]>(`/api/health/insights?metric=${metric}&lang=${lang}`),
};
