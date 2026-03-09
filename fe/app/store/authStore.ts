'use client';

import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import type { MemberInfo } from '@/app/types/auth';

interface AuthState {
  accessToken: string | null;
  member: MemberInfo | null;
  isLoggedIn: boolean;
  setAuth: (token: string, member: MemberInfo) => void;
  clearAuth: () => void;
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set) => ({
      accessToken: null,
      member: null,
      isLoggedIn: false,

      setAuth: (token, member) => {
        localStorage.setItem('accessToken', token);
        set({ accessToken: token, member, isLoggedIn: true });
      },

      clearAuth: () => {
        localStorage.removeItem('accessToken');
        set({ accessToken: null, member: null, isLoggedIn: false });
      },
    }),
    {
      name: 'auth-storage',
      partialize: (state) => ({
        accessToken: state.accessToken,
        member: state.member,
        isLoggedIn: state.isLoggedIn,
      }),
    }
  )
);
