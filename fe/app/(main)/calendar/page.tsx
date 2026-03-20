'use client';

import { useState, useMemo } from 'react';
import { ChevronLeft, ChevronRight, X } from 'lucide-react';
import { useQuery } from '@tanstack/react-query';
import { dashboardApi } from '@/app/api/endpoints/dashboard';
import { useDashboardTransactions } from '@/app/hooks/useDashboard';
import { formatCurrency } from '@/app/lib/formatCurrency';
import {
  formatYearMonth,
  formatTime,
  getCurrentYearMonth,
  prevYearMonth,
  nextYearMonth,
  isCurrentOrPastMonth,
} from '@/app/lib/formatDate';
import type { TransactionItem } from '@/app/types/dashboard';

const CATEGORY_MAP: Record<string, string> = {
  'CG-3fa85f6425e811e': '주유',
  'CG-4fa85f6425ad1d3': '대형마트',
  'CG-4fa85f6455cad4a': '교통',
  'CG-6dd85f6425ez11o': '교육/육아',
  'CG-7fa85f6425bc311': '통신',
  'CG-8fa85f6425e1123': '해외',
  'CG-9ca85f66311a23d': '생활',
};

const DAY_LABELS = ['일', '월', '화', '수', '목', '금', '토'];

function getCategoryName(categoryId: string | null): string {
  if (!categoryId) return '기타';
  return CATEGORY_MAP[categoryId] ?? '기타';
}

function buildCalendarDays(yearMonth: string) {
  const [year, month] = yearMonth.split('-').map(Number);
  const firstDay = new Date(year, month - 1, 1).getDay(); // 0=Sun
  const daysInMonth = new Date(year, month, 0).getDate();
  const cells: (number | null)[] = [];
  for (let i = 0; i < firstDay; i++) cells.push(null);
  for (let d = 1; d <= daysInMonth; d++) cells.push(d);
  // fill to complete last row
  while (cells.length % 7 !== 0) cells.push(null);
  return cells;
}

function getSpendingIntensity(amount: number, maxAmount: number): string {
  if (amount === 0 || maxAmount === 0) return '';
  const ratio = amount / maxAmount;
  if (ratio > 0.75) return 'bg-[#3182f6] text-white';
  if (ratio > 0.5) return 'bg-[#6ea8fe] text-white';
  if (ratio > 0.25) return 'bg-[#bfdbfe] text-[var(--text-main)]';
  return 'bg-[#edf2ff] text-[var(--text-main)]';
}

export default function CalendarPage() {
  const [month, setMonth] = useState(getCurrentYearMonth());
  const [selectedDate, setSelectedDate] = useState<string | null>(null);

  const { data: dailyData, isLoading: loadingDaily } = useQuery({
    queryKey: ['dashboard', 'daily', month],
    queryFn: () => dashboardApi.getDaily(month),
    enabled: !!month,
  });

  const { data: txData } = useDashboardTransactions(month, 'all', 1, 100);

  const dailyMap = useMemo(() => {
    const map: Record<string, { totalSpent: number; transactionCount: number }> = {};
    dailyData?.daily.forEach((d) => {
      map[d.date] = { totalSpent: d.totalSpent, transactionCount: d.transactionCount };
    });
    return map;
  }, [dailyData]);

  const maxAmount = useMemo(
    () => Math.max(...(dailyData?.daily.map((d) => d.totalSpent) ?? [0])),
    [dailyData]
  );

  const txByDate = useMemo(() => {
    const map: Record<string, TransactionItem[]> = {};
    txData?.transactions.forEach((tx) => {
      if (!map[tx.transactionDate]) map[tx.transactionDate] = [];
      map[tx.transactionDate].push(tx);
    });
    return map;
  }, [txData]);

  const cells = useMemo(() => buildCalendarDays(month), [month]);
  const [year, monthNum] = month.split('-').map(Number);

  const selectedTxs = selectedDate ? (txByDate[selectedDate] ?? []) : [];
  const selectedSpending = selectedDate ? dailyMap[selectedDate] : null;

  return (
    <div className="space-y-5">
      <div>
        <h1 className="text-xl font-bold text-[var(--text-main)]">소비 캘린더</h1>
        <p className="text-sm text-[var(--text-sub)]">날짜별 지출 현황을 한눈에 확인합니다.</p>
      </div>

      {/* 월 선택 */}
      <div className="flex items-center gap-1 rounded-xl border border-[var(--line)] bg-white px-2 py-1.5 shadow-sm w-fit">
        <button
          onClick={() => { setMonth(prevYearMonth(month)); setSelectedDate(null); }}
          className="rounded-lg p-1 hover:bg-[var(--sidebar-surface)]"
        >
          <ChevronLeft className="h-4 w-4 text-[var(--text-sub)]" />
        </button>
        <span className="min-w-[100px] text-center text-sm font-semibold text-[var(--text-main)]">
          {formatYearMonth(month)}
        </span>
        <button
          onClick={() => { setMonth(nextYearMonth(month)); setSelectedDate(null); }}
          disabled={!isCurrentOrPastMonth(nextYearMonth(month))}
          className="rounded-lg p-1 hover:bg-[var(--sidebar-surface)] disabled:opacity-30"
        >
          <ChevronRight className="h-4 w-4 text-[var(--text-sub)]" />
        </button>
      </div>

      <div className="flex gap-5">
        {/* 캘린더 */}
        <div className="flex-1 min-w-0">
          <div className="rounded-2xl border border-[var(--line)] bg-white shadow-sm overflow-hidden">
            {/* 요일 헤더 */}
            <div className="grid grid-cols-7 border-b border-[var(--line)]">
              {DAY_LABELS.map((day, i) => (
                <div
                  key={day}
                  className={`py-2.5 text-center text-xs font-semibold ${
                    i === 0 ? 'text-red-400' : i === 6 ? 'text-blue-400' : 'text-[var(--text-sub)]'
                  }`}
                >
                  {day}
                </div>
              ))}
            </div>

            {/* 날짜 그리드 */}
            {loadingDaily ? (
              <div className="grid grid-cols-7">
                {[...Array(35)].map((_, i) => (
                  <div key={i} className="h-16 border-b border-r border-[var(--line)] p-1.5 last:border-r-0">
                    <div className="h-full animate-pulse rounded-lg bg-[var(--sidebar-surface)]" />
                  </div>
                ))}
              </div>
            ) : (
              <div className="grid grid-cols-7">
                {cells.map((day, idx) => {
                  if (!day) {
                    return (
                      <div
                        key={`empty-${idx}`}
                        className="h-16 border-b border-r border-[var(--line)] bg-[var(--bg)] last:border-r-0"
                      />
                    );
                  }
                  const dateStr = `${year}-${String(monthNum).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
                  const spending = dailyMap[dateStr];
                  const intensity = spending ? getSpendingIntensity(spending.totalSpent, maxAmount) : '';
                  const isSelected = selectedDate === dateStr;
                  const dayOfWeek = idx % 7;

                  return (
                    <button
                      key={dateStr}
                      onClick={() => setSelectedDate(isSelected ? null : dateStr)}
                      className={`relative h-16 border-b border-r border-[var(--line)] p-1.5 text-left transition-all last:border-r-0 hover:ring-2 hover:ring-[var(--brand)] hover:ring-inset ${
                        isSelected ? 'ring-2 ring-[var(--brand)] ring-inset' : ''
                      }`}
                    >
                      <span
                        className={`mb-0.5 flex h-5 w-5 items-center justify-center rounded-full text-xs font-semibold ${
                          isSelected
                            ? 'bg-[var(--brand)] text-white'
                            : dayOfWeek === 0
                            ? 'text-red-400'
                            : dayOfWeek === 6
                            ? 'text-blue-400'
                            : 'text-[var(--text-main)]'
                        }`}
                      >
                        {day}
                      </span>
                      {spending && spending.totalSpent > 0 && (
                        <div className={`rounded px-1 py-0.5 ${intensity}`}>
                          <p className="text-[10px] font-semibold leading-tight truncate">
                            {formatCurrency(spending.totalSpent)}
                          </p>
                        </div>
                      )}
                    </button>
                  );
                })}
              </div>
            )}
          </div>

          {/* 범례 */}
          <div className="mt-3 flex items-center gap-2">
            <span className="text-xs text-[var(--text-sub)]">지출 강도</span>
            <div className="flex gap-1">
              {['bg-[#edf2ff]', 'bg-[#bfdbfe]', 'bg-[#6ea8fe]', 'bg-[#3182f6]'].map((cls) => (
                <div key={cls} className={`h-3 w-5 rounded ${cls}`} />
              ))}
            </div>
            <span className="text-xs text-[var(--text-sub)]">높음</span>
          </div>
        </div>

        {/* 선택일 상세 패널 */}
        {selectedDate && (
          <div className="w-72 shrink-0">
            <div className="rounded-2xl border border-[var(--line)] bg-white shadow-sm">
              <div className="flex items-center justify-between border-b border-[var(--line)] px-4 py-3">
                <div>
                  <p className="text-sm font-bold text-[var(--text-main)]">
                    {selectedDate.slice(5).replace('-', '월 ')}일
                  </p>
                  {selectedSpending && (
                    <p className="text-xs text-[var(--text-sub)]">
                      {selectedSpending.transactionCount}건 · {formatCurrency(selectedSpending.totalSpent)}
                    </p>
                  )}
                </div>
                <button
                  onClick={() => setSelectedDate(null)}
                  className="rounded-lg p-1 hover:bg-[var(--sidebar-surface)]"
                >
                  <X className="h-4 w-4 text-[var(--text-sub)]" />
                </button>
              </div>

              <div className="max-h-96 overflow-y-auto">
                {selectedTxs.length === 0 ? (
                  <div className="flex h-24 items-center justify-center text-sm text-[var(--text-sub)]">
                    거래 내역 없음
                  </div>
                ) : (
                  <ul className="divide-y divide-[var(--line)]">
                    {selectedTxs.map((tx) => (
                      <li key={tx.id} className="px-4 py-3">
                        <div className="flex items-start justify-between gap-2">
                          <div className="min-w-0">
                            <p className="truncate text-sm font-medium text-[var(--text-main)]">
                              {tx.merchantName || '알 수 없음'}
                            </p>
                            <p className="text-xs text-[var(--text-sub)]">
                              {tx.transactionTime ? formatTime(tx.transactionTime) : ''}
                              {' · '}
                              {getCategoryName(tx.categoryId)}
                            </p>
                          </div>
                          <span className="shrink-0 text-sm font-bold text-[var(--text-main)]">
                            {formatCurrency(tx.amount)}
                          </span>
                        </div>
                      </li>
                    ))}
                  </ul>
                )}
              </div>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
