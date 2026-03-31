import { View, Text, ScrollView, StyleSheet, TouchableOpacity } from 'react-native';
import { useTranslation } from 'react-i18next';
import { useQuery } from '@tanstack/react-query';
import { healthService } from '@/services/healthService';
import { useAppStore } from '@/store/useAppStore';
import { AiInsight } from '@/types';

function InsightCard({ insight }: { readonly insight: AiInsight }) {
  const { t } = useTranslation();
  const severityColors: Record<string, string> = {
    INFO: '#4CAF50',
    WARNING: '#FF9800',
    ALERT: '#F44336',
  };

  return (
    <View style={[styles.card, { borderLeftColor: severityColors[insight.severity] ?? '#888' }]}>
      <Text style={styles.severityLabel}>{t(`severity.${insight.severity}`)}</Text>
      <Text style={styles.insightMessage}>{insight.message}</Text>
      {insight.suggestion != null && (
        <Text style={styles.insightSuggestion}>{insight.suggestion}</Text>
      )}
    </View>
  );
}

export default function DashboardScreen() {
  const { t } = useTranslation();
  const { language } = useAppStore();

  const { data: insights, isLoading, refetch } = useQuery({
    queryKey: ['health-insights', language],
    queryFn: () => healthService.getInsights('HEART_RATE', language),
    refetchInterval: 60_000,
  });

  return (
    <ScrollView style={styles.container} contentContainerStyle={styles.content}>
      <Text style={styles.title}>{t('dashboard.title')}</Text>
      <Text style={styles.subtitle}>{t('dashboard.subtitle')}</Text>

      <View style={styles.section}>
        <Text style={styles.sectionTitle}>{t('dashboard.latestInsights')}</Text>
        {isLoading && <Text style={styles.loading}>{t('common.loading')}</Text>}
        {insights != null && insights.length === 0 && (
          <Text style={styles.noData}>{t('dashboard.noInsights')}</Text>
        )}
        {insights?.map((insight, idx) => (
          <InsightCard key={`${insight.scenarioId}-${idx}`} insight={insight} />
        ))}
      </View>

      <TouchableOpacity style={styles.refreshButton} onPress={() => void refetch()}>
        <Text style={styles.refreshButtonText}>{t('common.retry')}</Text>
      </TouchableOpacity>
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#1a1a2e' },
  content: { padding: 16 },
  title: { fontSize: 28, fontWeight: 'bold', color: '#fff', marginBottom: 4 },
  subtitle: { fontSize: 14, color: '#aaa', marginBottom: 24 },
  section: { marginBottom: 24 },
  sectionTitle: { fontSize: 18, fontWeight: '600', color: '#fff', marginBottom: 12 },
  loading: { color: '#aaa' },
  noData: { color: '#666', fontStyle: 'italic' },
  card: {
    backgroundColor: '#16213e',
    borderRadius: 8,
    padding: 16,
    marginBottom: 12,
    borderLeftWidth: 4,
  },
  severityLabel: { fontSize: 11, fontWeight: 'bold', color: '#aaa', marginBottom: 4 },
  insightMessage: { fontSize: 15, color: '#fff', marginBottom: 6 },
  insightSuggestion: { fontSize: 13, color: '#aaa', fontStyle: 'italic' },
  refreshButton: {
    backgroundColor: '#4CAF50',
    borderRadius: 8,
    padding: 14,
    alignItems: 'center',
  },
  refreshButtonText: { color: '#fff', fontWeight: '600', fontSize: 16 },
});
