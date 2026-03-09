'use client';

import { useState } from 'react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { RefreshCw } from 'lucide-react';
import { syncApi } from '@/app/api/endpoints/sync';
import { useAuthStore } from '@/app/store/authStore';
import { getCurrentYearMonth } from '@/app/lib/formatDate';

export default function SettingsPage() {
  const { member } = useAuthStore();
  const queryClient = useQueryClient();

  const [startDate, setStartDate] = useState(`${getCurrentYearMonth()}-01`);
  const [endDate, setEndDate] = useState(() => {
    const now = new Date();
    return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`;
  });
  const [syncResult, setSyncResult] = useState<string | null>(null);

  const syncMutation = useMutation({
    mutationFn: () => syncApi.sync({ startDate, endDate }),
    onSuccess: (data) => {
      setSyncResult(`동기화 완료 — ${data.syncedTransactions}건 조회 / ${data.newTransactions}건 신규 저장`);
      queryClient.invalidateQueries({ queryKey: ['dashboard'] });
    },
    onError: () => {
      setSyncResult('동기화에 실패했습니다. SSAFY 금융망 연결을 확인해주세요.');
    },
  });

  return (
    <div className="mx-auto max-w-xl space-y-5">
      <div>
        <h1 className="text-xl font-bold text-[var(--text-main)]">설정</h1>
        <p className="text-sm text-[var(--text-sub)]">계정 정보 및 데이터 동기화</p>
      </div>

      {/* 프로필 */}
      <div className="rounded-2xl border border-[var(--line)] bg-white p-5 shadow-sm">
        <h2 className="mb-3 text-sm font-bold text-[var(--text-main)]">프로필</h2>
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

      {/* 거래내역 동기화 */}
      <div className="rounded-2xl border border-[var(--line)] bg-white p-5 shadow-sm">
        <h2 className="mb-3 text-sm font-bold text-[var(--text-main)]">거래내역 동기화</h2>
        <p className="mb-4 text-xs text-[var(--text-sub)]">
          SSAFY 금융망에서 계좌/카드 거래내역을 가져옵니다.
        </p>
        <div className="mb-4 flex gap-3">
          <div className="flex-1">
            <label className="mb-1 block text-xs text-[var(--text-sub)]">시작일</label>
            <input
              type="date"
              value={startDate}
              onChange={(e) => setStartDate(e.target.value)}
              className="w-full rounded-lg border border-[var(--line)] px-3 py-2 text-sm outline-none focus:border-[var(--brand)]"
            />
          </div>
          <div className="flex-1">
            <label className="mb-1 block text-xs text-[var(--text-sub)]">종료일</label>
            <input
              type="date"
              value={endDate}
              onChange={(e) => setEndDate(e.target.value)}
              className="w-full rounded-lg border border-[var(--line)] px-3 py-2 text-sm outline-none focus:border-[var(--brand)]"
            />
          </div>
        </div>
        <button
          onClick={() => { setSyncResult(null); syncMutation.mutate(); }}
          disabled={syncMutation.isPending}
          className="flex w-full items-center justify-center gap-2 rounded-lg bg-[var(--brand)] py-2.5 text-sm font-semibold text-white hover:opacity-90 disabled:opacity-50"
        >
          <RefreshCw className={`h-4 w-4 ${syncMutation.isPending ? 'animate-spin' : ''}`} strokeWidth={2} />
          {syncMutation.isPending ? '동기화 중...' : '지금 동기화'}
        </button>
        {syncResult && (
          <p className={`mt-3 rounded-lg px-3 py-2 text-xs ${syncResult.includes('실패') ? 'bg-red-50 text-red-600' : 'bg-green-50 text-green-700'}`}>
            {syncResult}
          </p>
        )}
      </div>
    </div>
  );
}
