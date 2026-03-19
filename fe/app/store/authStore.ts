'use client';

import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import type { MemberInfo } from '@/app/types/auth';

interface AuthState {
  accessToken: string | null;
  member: MemberInfo | null;
  isLoggedIn: boolean;
  _hasHydrated: boolean;
  setAuth: (token: string, member: MemberInfo) => void;
  clearAuth: () => void;
  setHasHydrated: (value: boolean) => void;
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set) => ({
      accessToken: null,
      member: null,
      isLoggedIn: false,
      _hasHydrated: false,

      setAuth: (token, member) => {
        localStorage.setItem('accessToken', token);
        set({ accessToken: token, member, isLoggedIn: true });
      },

      clearAuth: () => {
        localStorage.removeItem('accessToken');
        set({ accessToken: null, member: null, isLoggedIn: false });
      },

      setHasHydrated: (value) => set({ _hasHydrated: value }),
    }),
    {
      name: 'auth-storage',
      partialize: (state) => ({
        accessToken: state.accessToken,
        member: state.member,
        isLoggedIn: state.isLoggedIn,
      }),
      onRehydrateStorage: () => (state) => {
        state?.setHasHydrated(true);
      },
    }
  )
);
