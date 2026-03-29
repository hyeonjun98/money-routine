'use client';

import { useState, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import { motion, AnimatePresence } from 'motion/react';
import { LayoutDashboard, Microscope, FileSearch } from 'lucide-react';
import { useQueryClient } from '@tanstack/react-query';
import { authApi } from '@/app/api/endpoints/auth';
import { useAuthStore } from '@/app/store/authStore';

type Mode = 'landing' | 'login' | 'signup';

const FEATURE_CARDS = [
  {
    icon: LayoutDashboard,
    title: '소비 대시보드',
    desc: '카테고리별·월별·시간대별 소비를 한눈에 시각화합니다.',
  },
  {
    icon: Microscope,
    title: '소비 체질 진단',
    desc: 'AI가 당신의 소비 패턴을 분석해 소비 유형을 진단합니다.',
  },
  {
    icon: FileSearch,
    title: '소비 부검 리포트',
    desc: '월간 소비를 포렌식 스타일로 해부하는 종합 리포트입니다.',
  },
];

export default function LandingPage() {
  const router = useRouter();
  const queryClient = useQueryClient();
  const { isLoggedIn, _hasHydrated, setAuth } = useAuthStore();
  const [mode, setMode] = useState<Mode>('landing');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [nickname, setNickname] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (_hasHydrated && isLoggedIn) router.replace('/dashboard');
  }, [_hasHydrated, isLoggedIn, router]);

  const handleLogin = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const res = await authApi.login({ email, password });
      queryClient.clear();
      setAuth(res.accessToken, { memberId: res.memberId, email: res.email, nickname: res.nickname, profileUrl: null });
      router.push('/dashboard');
    } catch {
      setError('이메일 또는 비밀번호를 확인해주세요.');
    } finally {
      setLoading(false);
    }
  };

  const handleSignup = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      setError('올바른 이메일 형식(예: user@example.com)을 입력해주세요.');
      return;
    }
    setLoading(true);
    try {
      const res = await authApi.signup({ email, password, nickname });
      queryClient.clear();
      setAuth(res.accessToken, { memberId: res.memberId, email: res.email, nickname: res.nickname, profileUrl: null });
      router.push('/onboarding');
    } catch (err: unknown) {
      const axiosErr = err as { response?: { data?: { message?: string } } };
      setError(axiosErr?.response?.data?.message ?? '회원가입에 실패했습니다. 이미 사용 중인 이메일일 수 있습니다.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="flex min-h-screen flex-col bg-[var(--bg)]">
      {/* Hero */}
      <section className="flex flex-col items-center justify-center px-4 py-20 text-center">
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.5 }}
        >
          <p className="mb-3 text-sm font-semibold uppercase tracking-widest text-[var(--brand)]">
            SSAFY 금융 API 기반
          </p>
          <h1 className="mb-4 text-4xl font-bold text-[var(--text-main)] md:text-5xl">
            당신의 소비를<br />프로파일링합니다
          </h1>
          <p className="mb-8 text-base text-[var(--text-sub)]">
            소비 체질 진단 · 소비 부검 리포트 · AI 소비 상담
          </p>

          <AnimatePresence mode="wait">
            {mode === 'landing' && (
              <motion.div
                key="landing-btns"
                initial={{ opacity: 0 }}
                animate={{ opacity: 1 }}
                exit={{ opacity: 0 }}
                className="flex justify-center gap-3"
              >
                <button
                  onClick={() => setMode('login')}
                  className="rounded-xl bg-[var(--brand)] px-6 py-2.5 text-sm font-semibold text-white hover:opacity-90"
                >
                  로그인
                </button>
                <button
                  onClick={() => setMode('signup')}
                  className="rounded-xl border border-[var(--line)] bg-white px-6 py-2.5 text-sm font-semibold text-[var(--text-main)] hover:bg-[var(--sidebar-surface)]"
                >
                  회원가입
                </button>
              </motion.div>
            )}

            {(mode === 'login' || mode === 'signup') && (
              <motion.div
                key="auth-form"
                initial={{ opacity: 0, y: 10 }}
                animate={{ opacity: 1, y: 0 }}
                exit={{ opacity: 0 }}
                className="mx-auto w-full max-w-sm rounded-2xl border border-[var(--line)] bg-white p-6 shadow-sm"
              >
                <h2 className="mb-4 text-base font-bold text-[var(--text-main)]">
                  {mode === 'login' ? '로그인' : '회원가입'}
                </h2>
                <form onSubmit={mode === 'login' ? handleLogin : handleSignup} className="space-y-3">
                  <input
                    type="email"
                    placeholder="이메일"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    required
                    className="w-full rounded-lg border border-[var(--line)] px-3 py-2 text-sm outline-none focus:border-[var(--brand)] focus:ring-1 focus:ring-[var(--brand)]"
                  />
                  <input
                    type="password"
                    placeholder="비밀번호"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    required
                    className="w-full rounded-lg border border-[var(--line)] px-3 py-2 text-sm outline-none focus:border-[var(--brand)] focus:ring-1 focus:ring-[var(--brand)]"
                  />
                  {mode === 'signup' && (
                    <input
                      type="text"
                      placeholder="닉네임"
                      value={nickname}
                      onChange={(e) => setNickname(e.target.value)}
                      required
                      className="w-full rounded-lg border border-[var(--line)] px-3 py-2 text-sm outline-none focus:border-[var(--brand)] focus:ring-1 focus:ring-[var(--brand)]"
                    />
                  )}
                  {error && <p className="text-xs text-red-500">{error}</p>}
                  <button
                    type="submit"
                    disabled={loading}
                    className="w-full rounded-lg bg-[var(--brand)] py-2.5 text-sm font-semibold text-white hover:opacity-90 disabled:opacity-50"
                  >
                    {loading ? '처리 중...' : mode === 'login' ? '로그인' : '가입하기'}
                  </button>
                </form>
                <button
                  onClick={() => { setMode('landing'); setError(''); }}
                  className="mt-3 w-full text-xs text-[var(--text-sub)] hover:text-[var(--text-main)]"
                >
                  ← 돌아가기
                </button>
              </motion.div>
            )}
          </AnimatePresence>
        </motion.div>
      </section>

      {/* Feature Cards */}
      <section className="mx-auto grid w-full max-w-4xl gap-4 px-4 pb-20 md:grid-cols-3">
        {FEATURE_CARDS.map(({ icon: Icon, title, desc }, i) => (
          <motion.div
            key={title}
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.1 * i + 0.3 }}
            className="rounded-2xl border border-[var(--line)] bg-white p-5 shadow-sm"
          >
            <div className="mb-3 inline-flex h-10 w-10 items-center justify-center rounded-xl bg-[#edf2ff]">
              <Icon className="h-5 w-5 text-[var(--brand)]" strokeWidth={1.8} />
            </div>
            <h3 className="mb-1 text-sm font-bold text-[var(--text-main)]">{title}</h3>
            <p className="text-xs leading-5 text-[var(--text-sub)]">{desc}</p>
          </motion.div>
        ))}
      </section>
    </div>
  );
}
