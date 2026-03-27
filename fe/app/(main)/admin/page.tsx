'use client';

import { useState } from 'react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { Database, RefreshCw, CheckCircle, AlertCircle, ChevronDown, ChevronUp } from 'lucide-react';
import { devApi, type SeedResponse } from '@/app/api/endpoints/dev';
import { useAuthStore } from '@/app/store/authStore';

const ADMIN_EMAILS = ['cc@gmail.com'];

export default function AdminPage() {
  const { member } = useAuthStore();

  if (!member || !ADMIN_EMAILS.includes(member.email)) {
    return (
      <div className="flex flex-col items-center justify-center py-32 text-center">
        <p className="text-lg font-bold text-[var(--text-main)]">접근 권한이 없습니다</p>
        <p className="mt-1 text-sm text-[var(--text-sub)]">관리자 계정으로 로그인해주세요.</p>
      </div>
    );
  }
  const queryClient = useQueryClient();
  const [seedResult, setSeedResult] = useState<SeedResponse | null>(null);
  const [seedError, setSeedError] = useState<string | null>(null);
  const [showDetails, setShowDetails] = useState(false);

  const seedMutation = useMutation({
    mutationFn: (reset: boolean) => devApi.seed(reset),
    onSuccess: (data) => {
      setSeedResult(data);
      setSeedError(null);
      queryClient.invalidateQueries({ queryKey: ['dashboard'] });
      queryClient.invalidateQueries({ queryKey: ['diagnosis'] });
      queryClient.invalidateQueries({ queryKey: ['autopsy'] });
    },
    onError: (err: unknown) => {
      const msg =
        err instanceof Error ? err.message : '시딩에 실패했습니다. 서버 로그를 확인해주세요.';
      setSeedError(msg);
      setSeedResult(null);
    },
  });

  const handleSeed = (reset = false) => {
    setSeedResult(null);
    setSeedError(null);
    seedMutation.mutate(reset);
  };

  return (
    <div className="mx-auto max-w-xl space-y-5">
      <div>
        <h1 className="text-xl font-bold text-[var(--text-main)]">관리자</h1>
        <p className="text-sm text-[var(--text-sub)]">개발/테스트 전용 — 프로덕션 사용 금지</p>
      </div>

      {/* 현재 계정 */}
      <div className="rounded-2xl border border-[var(--line)] bg-white p-5 shadow-sm">
        <h2 className="mb-3 text-sm font-bold text-[var(--text-main)]">현재 계정</h2>
        <div className="space-y-2">
          <div className="flex items-center justify-between rounded-lg bg-[var(--bg)] px-3 py-2">
            <span className="text-xs text-[var(--text-sub)]">이메일</span>
            <span className="text-sm text-[var(--text-main)]">{member?.email ?? '-'}</span>
          </div>
          <div className="flex items-center justify-between rounded-lg bg-[var(--bg)] px-3 py-2">
            <span className="text-xs text-[var(--text-sub)]">닉네임</span>
            <span className="text-sm text-[var(--text-main)]">{member?.nickname ?? '-'}</span>
          </div>
        </div>
      </div>

      {/* 테스트 데이터 시딩 */}
      <div className="rounded-2xl border border-[var(--line)] bg-white p-5 shadow-sm">
        <div className="mb-1 flex items-center gap-2">
          <Database className="h-4 w-4 text-[var(--brand)]" strokeWidth={2} />
          <h2 className="text-sm font-bold text-[var(--text-main)]">테스트 데이터 시딩</h2>
        </div>
        <p className="mb-4 text-xs text-[var(--text-sub)]">
          현재 로그인한 계정에 계좌·카드 및 3개월치 거래내역 샘플 데이터를 생성합니다.
          이미 계좌/카드가 있으면 기존 것을 재사용합니다.
        </p>

        {/* 데이터 내용 안내 */}
        <button
          type="button"
          onClick={() => setShowDetails((v) => !v)}
          className="mb-4 flex w-full items-center justify-between rounded-lg border border-[var(--line)] bg-[var(--bg)] px-3 py-2 text-left"
        >
          <span className="text-xs font-medium text-[var(--text-sub)]">생성되는 데이터 보기</span>
          {showDetails ? (
            <ChevronUp className="h-3.5 w-3.5 text-[var(--text-sub)]" />
          ) : (
            <ChevronDown className="h-3.5 w-3.5 text-[var(--text-sub)]" />
          )}
        </button>

        {showDetails && (
          <div className="mb-4 rounded-lg border border-[var(--line)] bg-[var(--bg)] p-3 text-xs text-[var(--text-sub)] space-y-1">
            <p className="font-semibold text-[var(--text-main)]">카드 거래 30건 (월 10건 × 3개월)</p>
            <ul className="ml-2 space-y-0.5">
              <li>· 생활: 스타벅스, 배달의민족, 올리브영, 다이소 등</li>
              <li>· 교통: 지하철, 버스</li>
              <li>· 대형마트: 이마트, 홈플러스, 코스트코</li>
              <li>· 주유: SK에너지, GS칼텍스, 현대오일뱅크</li>
              <li>· 통신: SKT, KT, LG유플러스</li>
              <li>· 해외: 아마존, 알리익스프레스, 해외직구</li>
              <li>· 교육: 교보문고, 학원비</li>
            </ul>
            <p className="mt-2 font-semibold text-[var(--text-main)]">계좌 출금 6건 (월 2건 × 3개월)</p>
            <ul className="ml-2 space-y-0.5">
              <li>· ATM출금, 공과금 납부, 관리비</li>
            </ul>
            <p className="mt-2 text-[var(--text-sub)]">
              ※ 거래 날짜는 오늘 기준 최근 3개월로 자동 계산됩니다.
            </p>
          </div>
        )}

        <div className="flex gap-2">
          <button
            onClick={() => handleSeed(false)}
            disabled={seedMutation.isPending}
            className="flex flex-1 items-center justify-center gap-2 rounded-lg bg-[var(--brand)] py-2.5 text-sm font-semibold text-white hover:opacity-90 disabled:opacity-50"
          >
            <RefreshCw
              className={`h-4 w-4 ${seedMutation.isPending ? 'animate-spin' : ''}`}
              strokeWidth={2}
            />
            {seedMutation.isPending ? '시딩 중...' : '데이터 추가'}
          </button>
          <button
            onClick={() => handleSeed(true)}
            disabled={seedMutation.isPending}
            className="flex flex-1 items-center justify-center gap-2 rounded-lg border border-red-300 bg-red-50 py-2.5 text-sm font-semibold text-red-600 hover:bg-red-100 disabled:opacity-50"
          >
            <RefreshCw
              className={`h-4 w-4 ${seedMutation.isPending ? 'animate-spin' : ''}`}
              strokeWidth={2}
            />
            {seedMutation.isPending ? '처리 중...' : '초기화 후 재생성'}
          </button>
        </div>

        {seedResult && (
          <div className="mt-3 rounded-lg bg-green-50 p-3">
            <div className="mb-1 flex items-center gap-1.5">
              <CheckCircle className="h-4 w-4 text-green-600" strokeWidth={2} />
              <span className="text-xs font-semibold text-green-700">시딩 완료</span>
            </div>
            <div className="space-y-1 text-xs text-green-700">
              <p>거래내역 <strong>{seedResult.transactionsCreated}건</strong> 생성</p>
              <p>계좌: <code className="rounded bg-green-100 px-1">{seedResult.accountNo}</code></p>
              <p>카드: <code className="rounded bg-green-100 px-1">{seedResult.cardNo}</code></p>
              <p className="mt-1 text-green-600">{seedResult.message}</p>
            </div>
          </div>
        )}

        {seedError && (
          <div className="mt-3 flex items-start gap-1.5 rounded-lg bg-red-50 p-3">
            <AlertCircle className="mt-0.5 h-4 w-4 shrink-0 text-red-500" strokeWidth={2} />
            <p className="text-xs text-red-600">{seedError}</p>
          </div>
        )}
      </div>

      {/* 주의사항 */}
      <div className="rounded-2xl border border-amber-200 bg-amber-50 p-4">
        <p className="text-xs font-semibold text-amber-700">주의사항</p>
        <ul className="mt-1 space-y-0.5 text-xs text-amber-600">
          <li>· <strong>데이터 추가</strong>: 기존 데이터 유지하고 6개월치 추가 (중복 누적 주의)</li>
          <li>· <strong>초기화 후 재생성</strong>: 기존 seed 데이터 삭제 후 새로 생성 (배포 서버 최초 시연 시 권장)</li>
          <li>· 계좌/카드는 이미 있으면 새로 만들지 않고 기존 것을 사용합니다</li>
          <li>· 시딩 후 마이페이지에서 계좌/카드 연결 필요 (동기화 불필요)</li>
        </ul>
      </div>
    </div>
  );
}
