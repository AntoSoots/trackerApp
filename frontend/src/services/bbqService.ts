import { api } from './api';
import { AiInsight, TemperatureReading, TemperatureReadingPayload } from '../types';

export const bbqService = {
  getReadings: (sessionId: string, probe = 1): Promise<TemperatureReading[]> =>
    api.get<TemperatureReading[]>(
      `/api/bbq/sessions/${sessionId}/readings?probe=${probe}`
    ),

  ingestReading: (
    sessionId: string,
    payload: TemperatureReadingPayload
  ): Promise<{ status: string }> =>
    api.post<{ status: string }>(
      `/api/bbq/sessions/${sessionId}/readings`,
      payload
    ),

  getInsights: (sessionId: string, lang = 'en'): Promise<AiInsight[]> =>
    api.get<AiInsight[]>(
      `/api/bbq/sessions/${sessionId}/insights?lang=${lang}`
    ),
};
