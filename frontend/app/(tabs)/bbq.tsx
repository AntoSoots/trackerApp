import { View, Text, ScrollView, StyleSheet, TouchableOpacity } from 'react-native';
import { useTranslation } from 'react-i18next';
import { useQuery } from '@tanstack/react-query';
import { bbqService } from '@/services/bbqService';
import { useAppStore } from '@/store/useAppStore';

function ProbeCard({
  probeIndex,
  temp,
  target,
  label,
}: {
  readonly probeIndex: number;
  readonly temp: number | null;
  readonly target: number | null;
  readonly label: string;
}) {
  const tempColor = temp != null && temp > 65 && temp < 77 ? '#FF9800' : '#4CAF50';

  return (
    <View style={styles.probeCard}>
      <Text style={styles.probeLabel}>{label}</Text>
      <Text style={[styles.probeTemp, { color: tempColor }]}>
        {temp != null ? `${temp.toFixed(1)}°C` : '--'}
      </Text>
      {target != null && (
        <Text style={styles.probeTarget}>Target: {target}°C</Text>
      )}
    </View>
  );
}

export default function BbqScreen() {
  const { t } = useTranslation();
  const { language, activeBbqSessionId, setActiveBbqSessionId } = useAppStore();

  const sessionId = activeBbqSessionId ?? 'default-session';

  const { data: probe1 } = useQuery({
    queryKey: ['bbq-readings', sessionId, 1],
    queryFn: () => bbqService.getReadings(sessionId, 1),
    refetchInterval: activeBbqSessionId != null ? 30_000 : false,
    enabled: activeBbqSessionId != null,
  });

  const { data: probe2 } = useQuery({
    queryKey: ['bbq-readings', sessionId, 2],
    queryFn: () => bbqService.getReadings(sessionId, 2),
    refetchInterval: activeBbqSessionId != null ? 30_000 : false,
    enabled: activeBbqSessionId != null,
  });

  const { data: insights } = useQuery({
    queryKey: ['bbq-insights', sessionId, language],
    queryFn: () => bbqService.getInsights(sessionId, language),
    refetchInterval: activeBbqSessionId != null ? 60_000 : false,
    enabled: activeBbqSessionId != null,
  });

  const latestProbe1 = probe1?.[probe1.length - 1]?.temperatureCelsius ?? null;
  const latestProbe2 = probe2?.[probe2.length - 1]?.temperatureCelsius ?? null;

  const stallDetected = insights?.some(i => i.severity === 'INFO' && i.scenarioId === 'BBQ_MONITOR');

  return (
    <ScrollView style={styles.container} contentContainerStyle={styles.content}>
      <Text style={styles.title}>{t('bbq.title')}</Text>

      {activeBbqSessionId != null ? (
        <>
          <View style={styles.sessionBanner}>
            <Text style={styles.sessionActive}>{t('bbq.session.active')}</Text>
            <TouchableOpacity
              style={styles.endButton}
              onPress={() => setActiveBbqSessionId(null)}
            >
              <Text style={styles.endButtonText}>{t('bbq.session.end')}</Text>
            </TouchableOpacity>
          </View>

          {stallDetected === true && (
            <View style={styles.stallBanner}>
              <Text style={styles.stallTitle}>{t('bbq.stall.detected')}</Text>
              <Text style={styles.stallDesc}>{t('bbq.stall.description')}</Text>
            </View>
          )}

          <View style={styles.probesGrid}>
            <ProbeCard
              probeIndex={1}
              temp={latestProbe1}
              target={95}
              label={t('bbq.probe', { index: 1 })}
            />
            <ProbeCard
              probeIndex={2}
              temp={latestProbe2}
              target={90}
              label={t('bbq.probe', { index: 2 })}
            />
          </View>

          <View style={styles.section}>
            <Text style={styles.sectionTitle}>{t('bbq.insights')}</Text>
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
        </>
      ) : (
        <View style={styles.noSession}>
          <Text style={styles.noSessionText}>{t('common.noData')}</Text>
          <TouchableOpacity
            style={styles.startButton}
            onPress={() => {
              const newSessionId = `session-${Date.now()}`;
              setActiveBbqSessionId(newSessionId);
            }}
          >
            <Text style={styles.startButtonText}>{t('bbq.session.start')}</Text>
          </TouchableOpacity>
        </View>
      )}
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#1a1a2e' },
  content: { padding: 16 },
  title: { fontSize: 28, fontWeight: 'bold', color: '#fff', marginBottom: 16 },
  sessionBanner: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    backgroundColor: '#1B5E20',
    borderRadius: 8,
    padding: 12,
    marginBottom: 16,
  },
  sessionActive: { color: '#4CAF50', fontWeight: '600' },
  endButton: { backgroundColor: '#F44336', borderRadius: 6, paddingHorizontal: 12, paddingVertical: 6 },
  endButtonText: { color: '#fff', fontWeight: '600' },
  stallBanner: {
    backgroundColor: '#E65100',
    borderRadius: 8,
    padding: 14,
    marginBottom: 16,
  },
  stallTitle: { fontSize: 16, fontWeight: 'bold', color: '#fff', marginBottom: 4 },
  stallDesc: { color: '#ffcc80', fontSize: 13 },
  probesGrid: { flexDirection: 'row', gap: 12, marginBottom: 24 },
  probeCard: {
    backgroundColor: '#16213e',
    borderRadius: 12,
    padding: 16,
    flex: 1,
  },
  probeLabel: { fontSize: 12, color: '#aaa', marginBottom: 4 },
  probeTemp: { fontSize: 32, fontWeight: 'bold' },
  probeTarget: { fontSize: 12, color: '#888', marginTop: 4 },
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
  noSession: { alignItems: 'center', paddingTop: 40 },
  noSessionText: { color: '#aaa', marginBottom: 24, fontSize: 16 },
  startButton: {
    backgroundColor: '#4CAF50',
    borderRadius: 8,
    paddingHorizontal: 32,
    paddingVertical: 14,
  },
  startButtonText: { color: '#fff', fontWeight: '600', fontSize: 16 },
});
