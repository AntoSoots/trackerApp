import { create } from 'zustand';
import { persist, createJSONStorage } from 'zustand/middleware';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { Language } from '../types';
import i18n from '../i18n';

interface AppState {
  language: Language;
  authToken: string | null;
  activeBbqSessionId: string | null;

  setLanguage: (lang: Language) => void;
  setAuthToken: (token: string | null) => void;
  setActiveBbqSessionId: (id: string | null) => void;
}

export const useAppStore = create<AppState>()(
  persist(
    (set) => ({
      language: 'en',
      authToken: null,
      activeBbqSessionId: null,

      setLanguage: (lang) => {
        void i18n.changeLanguage(lang);
        set({ language: lang });
      },

      setAuthToken: (token) => set({ authToken: token }),

      setActiveBbqSessionId: (id) => set({ activeBbqSessionId: id }),
    }),
    {
      name: 'trackerapp-store',
      storage: createJSONStorage(() => AsyncStorage),
    }
  )
);
