'use client';

import { useState, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import {
  LayoutDashboard,
  Microscope,
  FileSearch,
  MessageCircle,
  CheckCircle,
  ArrowRight,
  Wallet,
  CreditCard,
} from 'lucide-react';
import { useAuthStore } from '@/app/store/authStore';
import { useAccounts } from '@/app/hooks/useAccounts';
import { useCards } from '@/app/hooks/useCards';
import { formatCurrency } from '@/app/lib/formatCurrency';

const STEPS = ['환영합니다', '연동 확인', '시작하기'];

const FEATURES = [
  { icon: LayoutDashboard, title: '소비 대시보드', desc: '카테고리별·월별·시간대별 소비 시각화' },
  { icon: Microscope, title: '소비 체질 진단', desc: 'AI가 당신의 소비 유형을 분석' },
  { icon: FileSearch, title: '소비 부검 리포트', desc: '월간 소비를 포렌식 스타일로 해부' },
  { icon: MessageCircle, title: 'AI 소비 상담', desc: '내 데이터 기반 자연어 질의응답' },
];

export default function OnboardingPage() {
  const router = useRouter();
  const { isLoggedIn, _hasHydrated, member } = useAuthStore();
  const [step, setStep] = useState(0);
  const { data: accounts, isLoading: loadingAccounts } = useAccounts();
  const { data: cards, isLoading: loadingCards } = useCards();

  useEffect(() => {
    if (_hasHydrated && !isLoggedIn) router.replace('/');
  }, [_hasHydrated, isLoggedIn, router]);

  if (!_hasHydrated || !isLoggedIn) return null;

  return (
    <div className="flex min-h-screen flex-col items-center justify-center bg-[var(--bg)] px-4 py-12">
      {/* 로고 */}
      <p className="mb-8 text-sm font-bold text-[var(--brand)]">소비 프로파일러</p>

      {/* 진행 표시바 */}
      <div className="mb-10 flex items-center gap-2">
        {STEPS.map((label, i) => (
          <div key={label} className="flex items-center gap-2">
            <div className="flex items-center gap-2">
              <div
                className={`flex h-7 w-7 items-center justify-center rounded-full text-xs font-bold transition-colors ${
                  i < step
                    ? 'bg-[var(--brand)] text-white'
                    : i === step
                    ? 'bg-[var(--brand)] text-white'
                    : 'bg-[var(--sidebar-surface)] text-[var(--text-sub)]'
                }`}
              >
                {i < step ? <CheckCircle className="h-4 w-4" /> : i + 1}
              </div>
              <span
                className={`text-sm font-medium ${
                  i === step ? 'text-[var(--text-main)]' : 'text-[var(--text-sub)]'
                }`}
              >
                {label}
              </span>
            </div>
            {i < STEPS.length - 1 && (
              <div className={`h-px w-10 ${i < step ? 'bg-[var(--brand)]' : 'bg-[var(--line)]'}`} />
            )}
          </div>
        ))}
      </div>

      {/* 콘텐츠 카드 */}
      <div className="w-full max-w-lg rounded-2xl border border-[var(--line)] bg-white p-8 shadow-sm">
        {/* Step 1: 환영 */}
        {step === 0 && (
          <div>
            <h1 className="mb-1 text-2xl font-bold text-[var(--text-main)]">
              안녕하세요, {member?.nickname}님!
            </h1>
            <p className="mb-6 text-sm text-[var(--text-sub)]">
              소비 프로파일러의 핵심 기능을 소개합니다.
            </p>
            <div className="grid grid-cols-2 gap-3">
              {FEATURES.map(({ icon: Icon, title, desc }) => (
                <div key={title} className="rounded-xl border border-[var(--line)] p-4">
                  <div className="mb-2 inline-flex h-9 w-9 items-center justify-center rounded-lg bg-[#edf2ff]">
                    <Icon className="h-4 w-4 text-[var(--brand)]" strokeWidth={1.8} />
                  </div>
                  <p className="mb-1 text-sm font-semibold text-[var(--text-main)]">{title}</p>
                  <p className="text-xs leading-5 text-[var(--text-sub)]">{desc}</p>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* Step 2: 계좌/카드 연동 확인 */}
        {step === 1 && (
          <div>
            <h2 className="mb-1 text-xl font-bold text-[var(--text-main)]">계좌 · 카드 연동 확인</h2>
            <p className="mb-6 text-sm text-[var(--text-sub)]">
              SSAFY 금융망을 통해 자동 연동된 자산 현황입니다.
            </p>

            {loadingAccounts || loadingCards ? (
              <div className="flex h-32 items-center justify-center">
                <div className="h-6 w-6 animate-spin rounded-full border-2 border-[var(--brand)] border-t-transparent" />
              </div>
            ) : (
              <div className="space-y-5">
                {/* 계좌 */}
                <div>
                  <div className="mb-2 flex items-center gap-1.5">
                    <Wallet className="h-3.5 w-3.5 text-[var(--text-sub)]" strokeWidth={2} />
                    <p className="text-xs font-semibold uppercase tracking-widest text-[var(--text-sub)]">
                      연동 계좌 ({accounts?.length ?? 0}개)
                    </p>
                  </div>
                  <div className="space-y-2">
                    {accounts?.map((acc) => (
                      <div
                        key={acc.accountNo}
                        className="flex items-center justify-between rounded-xl border border-[var(--line)] px-4 py-3"
                      >
                        <div>
                          <p className="text-sm font-medium text-[var(--text-main)]">{acc.bankName}</p>
                          <p className="text-xs text-[var(--text-sub)]">{acc.accountNo}</p>
                        </div>
                        <p className="text-sm font-semibold text-[var(--brand)]">
                          {formatCurrency(acc.accountBalance)}
                        </p>
                      </div>
                    ))}
                  </div>
                </div>

                {/* 카드 */}
                <div>
                  <div className="mb-2 flex items-center gap-1.5">
                    <CreditCard className="h-3.5 w-3.5 text-[var(--text-sub)]" strokeWidth={2} />
                    <p className="text-xs font-semibold uppercase tracking-widest text-[var(--text-sub)]">
                      연동 카드 ({cards?.length ?? 0}개)
                    </p>
                  </div>
                  <div className="space-y-2">
                    {cards?.map((card) => (
                      <div
                        key={card.cardNo}
                        className="flex items-center justify-between rounded-xl border border-[var(--line)] px-4 py-3"
                      >
                        <div>
                          <p className="text-sm font-medium text-[var(--text-main)]">{card.cardIssuer}</p>
                          <p className="text-xs text-[var(--text-sub)]">**** {card.cardNo.slice(-4)}</p>
                        </div>
                        <span className="rounded-full bg-[#edf2ff] px-2 py-0.5 text-xs font-medium text-[var(--brand)]">
                          연동됨
                        </span>
                      </div>
                    ))}
                  </div>
                </div>
              </div>
            )}
          </div>
        )}

        {/* Step 3: 완료 */}
        {step === 2 && (
          <div className="flex flex-col items-center py-4 text-center">
            <div className="mb-4 flex h-16 w-16 items-center justify-center rounded-2xl bg-[#edf2ff]">
              <CheckCircle className="h-8 w-8 text-[var(--brand)]" strokeWidth={1.8} />
            </div>
            <h2 className="mb-2 text-xl font-bold text-[var(--text-main)]">모든 준비가 완료됐어요!</h2>
            <p className="mb-6 text-sm text-[var(--text-sub)]">
              거래내역을 동기화하면 모든 AI 기능을 이용할 수 있어요.
            </p>
            <div className="w-full rounded-xl border border-[var(--line)] bg-[var(--bg)] p-4 text-left">
              <p className="mb-1 text-xs font-semibold text-[var(--text-sub)]">다음 단계</p>
              <p className="text-sm text-[var(--text-main)]">
                마이페이지에서 거래내역을 동기화하면
                <br />
                대시보드와 AI 분석을 바로 사용할 수 있습니다.
              </p>
            </div>
          </div>
        )}

        {/* 하단 버튼 */}
        <div className="mt-6 flex justify-between">
          <button
            onClick={() => (step > 0 ? setStep((s) => s - 1) : router.push('/'))}
            className="text-sm text-[var(--text-sub)] hover:text-[var(--text-main)]"
          >
            {step === 0 ? '← 로그아웃' : '← 이전'}
          </button>
          <button
            onClick={() =>
              step < STEPS.length - 1 ? setStep((s) => s + 1) : router.push('/dashboard')
            }
            className="flex items-center gap-1.5 rounded-xl bg-[var(--brand)] px-5 py-2 text-sm font-semibold text-white hover:opacity-90"
          >
            {step === STEPS.length - 1 ? '대시보드 시작' : '다음'}
            <ArrowRight className="h-4 w-4" />
          </button>
        </div>
      </div>
    </div>
  );
}
