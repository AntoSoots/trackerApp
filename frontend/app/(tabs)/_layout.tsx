import { Tabs } from 'expo-router';
import { useTranslation } from 'react-i18next';

export default function TabLayout() {
  const { t } = useTranslation();

  return (
    <Tabs
      screenOptions={{
        tabBarActiveTintColor: '#4CAF50',
        tabBarInactiveTintColor: '#888',
        tabBarStyle: { backgroundColor: '#1a1a2e' },
        headerStyle: { backgroundColor: '#1a1a2e' },
        headerTintColor: '#fff',
      }}
    >
      <Tabs.Screen
        name="index"
        options={{ title: t('tabs.dashboard') }}
      />
      <Tabs.Screen
        name="health"
        options={{ title: t('tabs.health') }}
      />
      <Tabs.Screen
        name="bbq"
        options={{ title: t('tabs.bbq') }}
      />
    </Tabs>
  );
}
