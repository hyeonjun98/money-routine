'use client';

import { useEffect } from 'react';
import { useRouter } from 'next/navigation';
import Header from '@/app/common/Header';
import { useAuthStore } from '@/app/store/authStore';

export default function MainLayout({ children }: { children: React.ReactNode }) {
  const router = useRouter();
  const { isLoggedIn, _hasHydrated } = useAuthStore();

  useEffect(() => {
    if (_hasHydrated && !isLoggedIn) {
      router.replace('/');
    }
  }, [_hasHydrated, isLoggedIn, router]);

  if (!_hasHydrated) return null;
  if (!isLoggedIn) return null;

  return (
    <div className="min-h-screen bg-[var(--bg)]">
      <Header />
      <main className="mx-auto max-w-7xl px-4 py-6 md:px-6">{children}</main>
    </div>
  );
}
