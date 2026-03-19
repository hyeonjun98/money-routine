'use client';

import { useState } from 'react';
import { RefreshCw } from 'lucide-react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import MonthSelector from './components/MonthSelector';
import SummaryCards from './components/SummaryCards';
import CategoryChart from './components/CategoryChart';
import TrendChart from './components/TrendChart';
import TransactionList from './components/TransactionList';
import {
  useDashboardSummary,
  useDashboardTransactions,
  useDashboardTrends,
} from '@/app/hooks/useDashboard';
import { syncApi } from '@/app/api/endpoints/sync';
import { getCurrentYearMonth } from '@/app/lib/formatDate';
import { formatYearMonth } from '@/app/lib/formatDate';

export default function DashboardPage() {
  const [month, setMonth] = useState(getCurrentYearMonth());
  const [selectedCategory, setSelectedCategory] = useState('all');
  const [page, setPage] = useState(1);
  const queryClient = useQueryClient();

  const { data: summary, isLoading: summaryLoading } = useDashboardSummary(month);
  const { data: txData, isLoading: txLoading } = useDashboardTransactions(
    month, selectedCategory, page, 20
  );
  const { data: trendsData } = useDashboardTrends(6);

  const handleCategoryChange = (category: string) => {
    setSelectedCategory(category);
    setPage(1);
  };

  const handleMonthChange = (newMonth: string) => {
    setMonth(newMonth);
    setSelectedCategory('all');
    setPage(1);
  };

  const syncMutation = useMutation({
    mutationFn: () => {
      const [year, m] = month.split('-').map(Number);
      const startDate = `${year}-${String(m).padStart(2, '0')}-01`;
      const lastDay = new Date(year, m, 0).getDate();
      const endDate = `${year}-${String(m).padStart(2, '0')}-${lastDay}`;
      return syncApi.sync({ startDate, endDate });
    },
    onSuccess: (data) => {
      alert(`동기화 완료: ${data.newTransactions}건 신규 저장`);
      queryClient.invalidateQueries({ queryKey: ['dashboard'] });
    },
    onError: () => {
      alert('동기화에 실패했습니다. 다시 시도해주세요.');
    },
  });

  return (
    <div className="space-y-5">
      {/* 상단 바 */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-xl font-bold text-[var(--text-main)]">소비 대시보드</h1>
          <p className="text-sm text-[var(--text-sub)]">{formatYearMonth(month)} 소비 현황입니다.</p>
        </div>
        <div className="flex items-center gap-3">
          <MonthSelector month={month} onChange={handleMonthChange} />
          <button
            onClick={() => syncMutation.mutate()}
            disabled={syncMutation.isPending}
            className="flex items-center gap-1.5 rounded-lg border border-[var(--line)] bg-white px-3 py-1.5 text-sm text-[var(--text-sub)] hover:bg-[var(--sidebar-surface)] disabled:opacity-50"
          >
            <RefreshCw className={`h-4 w-4 ${syncMutation.isPending ? 'animate-spin' : ''}`} strokeWidth={1.8} />
            동기화
          </button>
        </div>
      </div>

      {/* 요약 카드 */}
      {summaryLoading ? (
        <div className="grid grid-cols-2 gap-3 md:grid-cols-4">
          {Array.from({ length: 4 }).map((_, i) => (
            <div key={i} className="h-28 animate-pulse rounded-2xl bg-[var(--sidebar-surface)]" />
          ))}
        </div>
      ) : summary ? (
        <SummaryCards summary={summary} />
      ) : null}

      {/* 차트 영역 */}
      <div className="grid gap-4 md:grid-cols-2">
        <div className="rounded-2xl border border-[var(--line)] bg-white p-5 shadow-sm">
          <h2 className="mb-4 text-sm font-bold text-[var(--text-main)]">카테고리별 소비</h2>
          {summaryLoading ? (
            <div className="h-64 animate-pulse rounded-xl bg-[var(--sidebar-surface)]" />
          ) : (
            <CategoryChart data={summary?.categorySummary ?? []} />
          )}
        </div>

        <div className="rounded-2xl border border-[var(--line)] bg-white p-5 shadow-sm">
          <h2 className="mb-4 text-sm font-bold text-[var(--text-main)]">최근 6개월 소비 추이</h2>
          {!trendsData ? (
            <div className="h-64 animate-pulse rounded-xl bg-[var(--sidebar-surface)]" />
          ) : (
            <TrendChart trends={trendsData.trends} />
          )}
        </div>
      </div>

      {/* 거래 내역 */}
      {txLoading ? (
        <div className="h-64 animate-pulse rounded-2xl bg-[var(--sidebar-surface)]" />
      ) : (
        <TransactionList
          transactions={txData?.transactions ?? []}
          categories={summary?.categorySummary ?? []}
          selectedCategory={selectedCategory}
          onCategoryChange={handleCategoryChange}
          page={page}
          totalPages={txData?.pagination.totalPages ?? 1}
          onPageChange={setPage}
        />
      )}
    </div>
  );
}
