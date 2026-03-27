'use client';

import { useState } from 'react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { User, Wallet, CreditCard, RefreshCw, LogOut, Trash2, Plus, X, Link } from 'lucide-react';
import { useRouter } from 'next/navigation';
import { useAuthStore } from '@/app/store/authStore';
import { useAccounts, useAvailableAccounts, useLinkAccount } from '@/app/hooks/useAccounts';
import { useCards, useAvailableCards, useLinkCard } from '@/app/hooks/useCards';
import { syncApi } from '@/app/api/endpoints/sync';
import { authApi } from '@/app/api/endpoints/auth';
import { formatCurrency } from '@/app/lib/formatCurrency';
import { getCurrentYearMonth } from '@/app/lib/formatDate';

function maskCardNo(cardNo: string) {
  if (!cardNo || cardNo.length < 4) return cardNo;
  return `**** **** **** ${cardNo.slice(-4)}`;
}

export default function MyPage() {
  const router = useRouter();
  const { member, clearAuth } = useAuthStore();
  const queryClient = useQueryClient();

  const { data: accounts, isLoading: loadingAccounts } = useAccounts();
  const { data: cards, isLoading: loadingCards } = useCards();

  const [startDate, setStartDate] = useState(`${getCurrentYearMonth()}-01`);
  const [endDate, setEndDate] = useState(() => {
    const now = new Date();
    return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`;
  });
  const [syncResult, setSyncResult] = useState<string | null>(null);
  const [showDeleteConfirm, setShowDeleteConfirm] = useState(false);

  // 계좌 연결 모달
  const [showAccountModal, setShowAccountModal] = useState(false);
  const { data: availableAccounts, isLoading: loadingAvailableAccounts } = useAvailableAccounts(showAccountModal);
  const linkAccountMutation = useLinkAccount();

  // 카드 연결 모달
  const [showCardModal, setShowCardModal] = useState(false);
  const { data: availableCards, isLoading: loadingAvailableCards } = useAvailableCards(showCardModal);
  const linkCardMutation = useLinkCard();

  const syncMutation = useMutation({
    mutationFn: () => syncApi.sync({ startDate, endDate }),
    onSuccess: (data) => {
      setSyncResult(`동기화 완료 — ${data.syncedTransactions}건 조회 / ${data.newTransactions}건 신규 저장`);
      queryClient.invalidateQueries({ queryKey: ['dashboard'] });
      queryClient.invalidateQueries({ queryKey: ['accounts'] });
    },
    onError: () => {
      setSyncResult('동기화에 실패했습니다. SSAFY 금융망 연결을 확인해주세요.');
    },
  });

  const handleLogout = async () => {
    try { await authApi.logout(); } catch { /* ignore */ }
    queryClient.clear();
    clearAuth();
    router.push('/');
  };

  const handleDeleteAccount = async () => {
    try { await authApi.logout(); } catch { /* ignore */ }
    queryClient.clear();
    clearAuth();
    router.push('/');
  };

  return (
    <div className="mx-auto max-w-xl space-y-5">
      <div>
        <h1 className="text-xl font-bold text-[var(--text-main)]">마이페이지</h1>
        <p className="text-sm text-[var(--text-sub)]">프로필 및 연동 자산 관리</p>
      </div>

      {/* 프로필 */}
      <div className="rounded-2xl border border-[var(--line)] bg-white p-5 shadow-sm">
        <div className="mb-4 flex items-center gap-3">
          <div className="flex h-11 w-11 items-center justify-center rounded-2xl bg-[#edf2ff]">
            <User className="h-5 w-5 text-[var(--brand)]" strokeWidth={1.8} />
          </div>
          <div>
            <p className="text-sm font-bold text-[var(--text-main)]">{member?.nickname ?? '-'}</p>
            <p className="text-xs text-[var(--text-sub)]">{member?.email ?? '-'}</p>
          </div>
        </div>
        <div className="flex gap-2">
          <button
            onClick={handleLogout}
            className="flex flex-1 items-center justify-center gap-1.5 rounded-xl border border-[var(--line)] py-2 text-sm text-[var(--text-sub)] hover:bg-[var(--sidebar-surface)]"
          >
            <LogOut className="h-4 w-4" strokeWidth={1.8} />
            로그아웃
          </button>
          <button
            onClick={() => setShowDeleteConfirm(true)}
            className="flex flex-1 items-center justify-center gap-1.5 rounded-xl border border-red-200 py-2 text-sm text-red-500 hover:bg-red-50"
          >
            <Trash2 className="h-4 w-4" strokeWidth={1.8} />
            회원 탈퇴
          </button>
        </div>
        {showDeleteConfirm && (
          <div className="mt-3 rounded-xl border border-red-200 bg-red-50 p-4">
            <p className="mb-3 text-sm font-medium text-red-700">
              정말 탈퇴하시겠습니까? 모든 데이터가 삭제됩니다.
            </p>
            <div className="flex gap-2">
              <button
                onClick={() => setShowDeleteConfirm(false)}
                className="flex-1 rounded-lg border border-[var(--line)] py-1.5 text-xs text-[var(--text-sub)] hover:bg-white"
              >
                취소
              </button>
              <button
                onClick={handleDeleteAccount}
                className="flex-1 rounded-lg bg-red-500 py-1.5 text-xs font-semibold text-white hover:bg-red-600"
              >
                탈퇴하기
              </button>
            </div>
          </div>
        )}
      </div>

      {/* 연동 계좌 */}
      <div className="rounded-2xl border border-[var(--line)] bg-white p-5 shadow-sm">
        <div className="mb-4 flex items-center justify-between">
          <div className="flex items-center gap-2">
            <Wallet className="h-4 w-4 text-[var(--brand)]" strokeWidth={1.8} />
            <h2 className="text-sm font-bold text-[var(--text-main)]">연동 계좌</h2>
          </div>
          <button
            onClick={() => setShowAccountModal(true)}
            className="flex items-center gap-1 rounded-lg border border-[var(--brand)] px-2.5 py-1.5 text-xs font-semibold text-[var(--brand)] hover:bg-[#edf2ff]"
          >
            <Plus className="h-3.5 w-3.5" strokeWidth={2.5} />
            계좌 연결
          </button>
        </div>
        {loadingAccounts ? (
          <div className="space-y-2">
            {[1, 2].map((i) => <div key={i} className="h-14 animate-pulse rounded-xl bg-[var(--sidebar-surface)]" />)}
          </div>
        ) : accounts && accounts.length > 0 ? (
          <div className="space-y-2">
            {accounts.map((acc) => (
              <div key={acc.accountNo} className="flex items-center justify-between rounded-xl border border-[var(--line)] px-4 py-3">
                <div>
                  <p className="text-sm font-medium text-[var(--text-main)]">
                    {acc.bankName || acc.accountName || '계좌'}
                  </p>
                  <p className="text-xs text-[var(--text-sub)]">{acc.accountNo}</p>
                </div>
                <p className="text-sm font-bold text-[var(--brand)]">{formatCurrency(acc.balance)}</p>
              </div>
            ))}
          </div>
        ) : (
          <p className="text-sm text-[var(--text-sub)]">연동된 계좌가 없습니다.</p>
        )}
      </div>

      {/* 연동 카드 */}
      <div className="rounded-2xl border border-[var(--line)] bg-white p-5 shadow-sm">
        <div className="mb-4 flex items-center justify-between">
          <div className="flex items-center gap-2">
            <CreditCard className="h-4 w-4 text-[var(--brand)]" strokeWidth={1.8} />
            <h2 className="text-sm font-bold text-[var(--text-main)]">연동 카드</h2>
          </div>
          <button
            onClick={() => setShowCardModal(true)}
            className="flex items-center gap-1 rounded-lg border border-[var(--brand)] px-2.5 py-1.5 text-xs font-semibold text-[var(--brand)] hover:bg-[#edf2ff]"
          >
            <Plus className="h-3.5 w-3.5" strokeWidth={2.5} />
            카드 연결
          </button>
        </div>
        {loadingCards ? (
          <div className="space-y-2">
            {[1, 2].map((i) => <div key={i} className="h-14 animate-pulse rounded-xl bg-[var(--sidebar-surface)]" />)}
          </div>
        ) : cards && cards.length > 0 ? (
          <div className="space-y-2">
            {cards.map((card) => (
              <div key={card.cardNo} className="flex items-center justify-between rounded-xl border border-[var(--line)] px-4 py-3">
                <div>
                  <p className="text-sm font-medium text-[var(--text-main)]">{card.cardName || card.cardIssuer}</p>
                  <p className="text-xs text-[var(--text-sub)]">
                    {maskCardNo(card.cardNo)} · 만료 {card.expiryDate}
                  </p>
                </div>
                <span className="rounded-full bg-[#edf2ff] px-2.5 py-1 text-xs font-medium text-[var(--brand)]">연동됨</span>
              </div>
            ))}
          </div>
        ) : (
          <p className="text-sm text-[var(--text-sub)]">연동된 카드가 없습니다.</p>
        )}
      </div>

      {/* 거래내역 동기화 */}
      <div className="rounded-2xl border border-[var(--line)] bg-white p-5 shadow-sm">
        <div className="mb-1 flex items-center gap-2">
          <RefreshCw className="h-4 w-4 text-[var(--brand)]" strokeWidth={1.8} />
          <h2 className="text-sm font-bold text-[var(--text-main)]">거래내역 동기화</h2>
        </div>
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

      {/* 계좌 연결 모달 */}
      {showAccountModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 p-4">
          <div className="w-full max-w-sm rounded-2xl bg-white p-6 shadow-xl">
            <div className="mb-1 flex items-center justify-between">
              <h3 className="text-base font-bold text-[var(--text-main)]">계좌 연결</h3>
              <button onClick={() => setShowAccountModal(false)} className="rounded-lg p-1 hover:bg-[var(--sidebar-surface)]">
                <X className="h-4 w-4 text-[var(--text-sub)]" />
              </button>
            </div>
            <p className="mb-4 text-xs text-[var(--text-sub)]">내 계좌를 선택해 서비스에 연결하세요.</p>

            {loadingAvailableAccounts ? (
              <div className="space-y-2">
                {[1, 2].map((i) => <div key={i} className="h-16 animate-pulse rounded-xl bg-[var(--sidebar-surface)]" />)}
              </div>
            ) : availableAccounts && availableAccounts.length > 0 ? (
              <div className="space-y-2">
                {availableAccounts.map((acc) => (
                  <div key={acc.accountNo} className="flex items-center justify-between rounded-xl border border-[var(--line)] px-4 py-3">
                    <div>
                      <p className="text-sm font-medium text-[var(--text-main)]">
                        {acc.bankName || acc.accountName || '계좌'}
                      </p>
                      <p className="text-xs text-[var(--text-sub)]">{acc.accountNo}</p>
                      <p className="text-xs font-semibold text-[var(--brand)]">{formatCurrency(acc.balance)}</p>
                    </div>
                    <button
                      onClick={() =>
                        linkAccountMutation.mutate(acc.accountNo, {
                          onSuccess: () => setShowAccountModal(false),
                        })
                      }
                      disabled={linkAccountMutation.isPending}
                      className="flex items-center gap-1 rounded-lg bg-[var(--brand)] px-3 py-1.5 text-xs font-semibold text-white hover:opacity-90 disabled:opacity-50"
                    >
                      <Link className="h-3 w-3" strokeWidth={2.5} />
                      연결
                    </button>
                  </div>
                ))}
              </div>
            ) : (
              <div className="rounded-xl border border-[var(--line)] bg-[var(--sidebar-surface)] px-4 py-6 text-center">
                <p className="text-sm text-[var(--text-sub)]">연결 가능한 계좌가 없습니다.</p>
                <p className="mt-1 text-xs text-[var(--text-sub)]">관리자 메뉴에서 시딩을 먼저 실행해주세요.</p>
              </div>
            )}
            {linkAccountMutation.isError && (
              <p className="mt-2 text-xs text-red-500">연결에 실패했습니다. 다시 시도해주세요.</p>
            )}
          </div>
        </div>
      )}

      {/* 카드 연결 모달 */}
      {showCardModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 p-4">
          <div className="w-full max-w-sm rounded-2xl bg-white p-6 shadow-xl">
            <div className="mb-1 flex items-center justify-between">
              <h3 className="text-base font-bold text-[var(--text-main)]">카드 연결</h3>
              <button onClick={() => setShowCardModal(false)} className="rounded-lg p-1 hover:bg-[var(--sidebar-surface)]">
                <X className="h-4 w-4 text-[var(--text-sub)]" />
              </button>
            </div>
            <p className="mb-4 text-xs text-[var(--text-sub)]">내 카드를 선택해 서비스에 연결하세요.</p>

            {loadingAvailableCards ? (
              <div className="space-y-2">
                {[1, 2].map((i) => <div key={i} className="h-16 animate-pulse rounded-xl bg-[var(--sidebar-surface)]" />)}
              </div>
            ) : availableCards && availableCards.length > 0 ? (
              <div className="space-y-2">
                {availableCards.map((card) => (
                  <div key={card.cardNo} className="flex items-center justify-between rounded-xl border border-[var(--line)] px-4 py-3">
                    <div>
                      <p className="text-sm font-medium text-[var(--text-main)]">{card.cardName}</p>
                      <p className="text-xs text-[var(--text-sub)]">
                        {maskCardNo(card.cardNo)} · 만료 {card.cardExpiryDate}
                      </p>
                      <p className="text-xs text-[var(--text-sub)]">{card.cardIssuerName}</p>
                    </div>
                    <button
                      onClick={() =>
                        linkCardMutation.mutate(card.cardNo, {
                          onSuccess: () => setShowCardModal(false),
                        })
                      }
                      disabled={linkCardMutation.isPending}
                      className="flex items-center gap-1 rounded-lg bg-[var(--brand)] px-3 py-1.5 text-xs font-semibold text-white hover:opacity-90 disabled:opacity-50"
                    >
                      <Link className="h-3 w-3" strokeWidth={2.5} />
                      연결
                    </button>
                  </div>
                ))}
              </div>
            ) : (
              <div className="rounded-xl border border-[var(--line)] bg-[var(--sidebar-surface)] px-4 py-6 text-center">
                <p className="text-sm text-[var(--text-sub)]">연결 가능한 카드가 없습니다.</p>
                <p className="mt-1 text-xs text-[var(--text-sub)]">관리자 메뉴에서 시딩을 먼저 실행해주세요.</p>
              </div>
            )}
            {linkCardMutation.isError && (
              <p className="mt-2 text-xs text-red-500">연결에 실패했습니다. 다시 시도해주세요.</p>
            )}
          </div>
        </div>
      )}
    </div>
  );
}
