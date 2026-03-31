import { View, Text, ScrollView, StyleSheet, TouchableOpacity } from 'react-native';
import { useTranslation } from 'react-i18next';
import { useQuery } from '@tanstack/react-query';
import { healthService } from '@/services/healthService';
import { useAppStore } from '@/store/useAppStore';
import { HuaweiGT5ProPlugin } from '@/plugins/HuaweiGT5ProPlugin';

const plugin = new HuaweiGT5ProPlugin();

function MetricCard({
  label,
  value,
  unit,
}: {
  readonly label: string;
  readonly value: number | null;
  readonly unit: string;
}) {
  return (
    <View style={styles.metricCard}>
      <Text style={styles.metricLabel}>{label}</Text>
      <Text style={styles.metricValue}>
        {value != null ? `${value}` : '--'}
        <Text style={styles.metricUnit}> {unit}</Text>
      </Text>
    </View>
  );
}

export default function HealthScreen() {
  const { t } = useTranslation();
  const { language } = useAppStore();

  const { data: hrReadings } = useQuery({
    queryKey: ['health-readings', 'HEART_RATE'],
    queryFn: () => healthService.getReadings('HEART_RATE'),
    refetchInterval: 30_000,
  });

  const { data: insights, refetch: refetchInsights } = useQuery({
    queryKey: ['health-insights-full', language],
    queryFn: () => healthService.getInsights('HEART_RATE', language),
    refetchInterval: 60_000,
  });

  const latestHr = hrReadings?.[hrReadings.length - 1]?.value ?? null;

  const handleSync = async () => {
    const readings = await plugin.fetchReadings();
    for (const r of readings) {
      await healthService.ingestReading({
        metricType: r.type as import('@/types').MetricType,
        value: r.value,
        unit: r.unit,
      });
    }
    void refetchInsights();
  };

  return (
    <ScrollView style={styles.container} contentContainerStyle={styles.content}>
      <Text style={styles.title}>{t('health.title')}</Text>

      <View style={styles.metricsGrid}>
        <MetricCard label={t('health.heartRate')} value={latestHr} unit={t('health.unit.bpm')} />
        <MetricCard label={t('health.hrv')} value={null} unit={t('health.unit.ms')} />
        <MetricCard label={t('health.spo2')} value={null} unit={t('health.unit.percent')} />
        <MetricCard label={t('health.steps')} value={null} unit={t('health.unit.count')} />
      </View>

      <TouchableOpacity style={styles.syncButton} onPress={() => void handleSync()}>
        <Text style={styles.syncButtonText}>{t('health.sync')}</Text>
      </TouchableOpacity>

      <View style={styles.section}>
        <Text style={styles.sectionTitle}>{t('health.insights')}</Text>
        {insights?.map((insight, idx) => (
          <View key={`${insight.scenarioId}-${idx}`} style={styles.insightCard}>
            <Text style={styles.insightMessage}>{insight.message}</Text>
            {insight.suggestion != null && (
              <Text style={styles.insightSuggestion}>{insight.suggestion}</Text>
            )}
          </View>
        ))}
        {(insights == null || insights.length === 0) && (
          <Text style={styles.noData}>{t('common.noData')}</Text>
        )}
      </View>
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#1a1a2e' },
  content: { padding: 16 },
  title: { fontSize: 28, fontWeight: 'bold', color: '#fff', marginBottom: 16 },
  metricsGrid: { flexDirection: 'row', flexWrap: 'wrap', gap: 12, marginBottom: 16 },
  metricCard: {
    backgroundColor: '#16213e',
    borderRadius: 12,
    padding: 16,
    minWidth: '45%',
    flex: 1,
  },
  metricLabel: { fontSize: 12, color: '#aaa', marginBottom: 4 },
  metricValue: { fontSize: 28, fontWeight: 'bold', color: '#4CAF50' },
  metricUnit: { fontSize: 14, color: '#888' },
  syncButton: {
    backgroundColor: '#1976D2',
    borderRadius: 8,
    padding: 14,
    alignItems: 'center',
    marginBottom: 24,
  },
  syncButtonText: { color: '#fff', fontWeight: '600', fontSize: 16 },
  section: { marginBottom: 24 },
  sectionTitle: { fontSize: 18, fontWeight: '600', color: '#fff', marginBottom: 12 },
  insightCard: {
    backgroundColor: '#16213e',
    borderRadius: 8,
    padding: 14,
    marginBottom: 10,
  },
  insightMessage: { color: '#fff', fontSize: 14, marginBottom: 4 },
  insightSuggestion: { color: '#aaa', fontSize: 12, fontStyle: 'italic' },
  noData: { color: '#666', fontStyle: 'italic' },
});
