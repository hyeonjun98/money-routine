'use client';

import { useState, useMemo } from 'react';
import { Search, ChevronLeft, ChevronRight, Receipt, X, List, CalendarDays } from 'lucide-react';
import { useQuery } from '@tanstack/react-query';
import { useDashboardTransactions } from '@/app/hooks/useDashboard';
import { dashboardApi } from '@/app/api/endpoints/dashboard';
import { formatCurrency } from '@/app/lib/formatCurrency';
import {
  formatYearMonth,
  formatDate,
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

const CATEGORY_COLORS: Record<string, string> = {
  '주유': 'bg-amber-100 text-amber-700',
  '대형마트': 'bg-emerald-100 text-emerald-700',
  '교통': 'bg-blue-100 text-blue-700',
  '교육/육아': 'bg-violet-100 text-violet-700',
  '통신': 'bg-red-100 text-red-700',
  '해외': 'bg-orange-100 text-orange-700',
  '생활': 'bg-cyan-100 text-cyan-700',
  '기타': 'bg-[var(--sidebar-surface)] text-[var(--text-sub)]',
};

const FILTER_CATEGORIES = [
  { id: 'all', label: '전체' },
  { id: 'CG-3fa85f6425e811e', label: '주유' },
  { id: 'CG-4fa85f6425ad1d3', label: '대형마트' },
  { id: 'CG-4fa85f6455cad4a', label: '교통' },
  { id: 'CG-6dd85f6425ez11o', label: '교육/육아' },
  { id: 'CG-7fa85f6425bc311', label: '통신' },
  { id: 'CG-8fa85f6425e1123', label: '해외' },
  { id: 'CG-9ca85f66311a23d', label: '생활' },
];

const DAY_LABELS = ['일', '월', '화', '수', '목', '금', '토'];

function getCategoryName(categoryId: string | null): string {
  if (!categoryId) return '기타';
  return CATEGORY_MAP[categoryId] ?? '기타';
}

function getCategoryColor(name: string): string {
  return CATEGORY_COLORS[name] ?? CATEGORY_COLORS['기타'];
}

function buildCalendarDays(yearMonth: string) {
  const [year, month] = yearMonth.split('-').map(Number);
  const firstDay = new Date(year, month - 1, 1).getDay();
  const daysInMonth = new Date(year, month, 0).getDate();
  const cells: (number | null)[] = [];
  for (let i = 0; i < firstDay; i++) cells.push(null);
  for (let d = 1; d <= daysInMonth; d++) cells.push(d);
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

type Tab = 'list' | 'calendar';

export default function TransactionsPage() {
  const [month, setMonth] = useState(getCurrentYearMonth());
  const [activeTab, setActiveTab] = useState<Tab>('calendar');

  // 리스트 상태
  const [selectedCategory, setSelectedCategory] = useState('all');
  const [keyword, setKeyword] = useState('');
  const [page, setPage] = useState(1);

  // 캘린더 상태
  const [selectedDate, setSelectedDate] = useState<string | null>(null);

  // 리스트 데이터
  const { data, isLoading } = useDashboardTransactions(month, selectedCategory, page, 20);

  // 캘린더 데이터
  const { data: dailyData, isLoading: loadingDaily } = useQuery({
    queryKey: ['dashboard', 'daily', month],
    queryFn: () => dashboardApi.getDaily(month),
    enabled: !!month,
  });
  const { data: allTxData } = useDashboardTransactions(month, 'all', 1, 100);

  // 리스트 필터
  const filtered = useMemo(() => {
    if (!data?.transactions) return [];
    if (!keyword.trim()) return data.transactions;
    return data.transactions.filter((tx) =>
      (tx.merchantName ?? '').toLowerCase().includes(keyword.trim().toLowerCase())
    );
  }, [data?.transactions, keyword]);

  // 캘린더 계산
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
    allTxData?.transactions.forEach((tx) => {
      if (!map[tx.transactionDate]) map[tx.transactionDate] = [];
      map[tx.transactionDate].push(tx);
    });
    return map;
  }, [allTxData]);

  const cells = useMemo(() => buildCalendarDays(month), [month]);
  const [year, monthNum] = month.split('-').map(Number);
  const selectedTxs = selectedDate ? (txByDate[selectedDate] ?? []) : [];
  const selectedSpending = selectedDate ? dailyMap[selectedDate] : null;

  const handleMonthChange = (next: string) => {
    setMonth(next);
    setPage(1);
    setKeyword('');
    setSelectedDate(null);
  };

  const handleCategoryChange = (cat: string) => {
    setSelectedCategory(cat);
    setPage(1);
  };

  return (
    <div className="space-y-5">
      {/* 헤더 */}
      <div>
        <h1 className="text-xl font-bold text-[var(--text-main)]">소비 내역</h1>
        <p className="text-sm text-[var(--text-sub)]">월별 전체 거래내역을 조회하고 검색합니다.</p>
      </div>

      {/* 컨트롤 바 */}
      <div className="flex flex-wrap items-center gap-3">
        {/* 탭 */}
        <div className="flex rounded-xl border border-[var(--line)] bg-white p-1 shadow-sm">
          <button
            onClick={() => setActiveTab('list')}
            className={`flex items-center gap-1.5 rounded-lg px-3 py-1.5 text-xs font-medium transition-colors ${
              activeTab === 'list'
                ? 'bg-[var(--brand)] text-white'
                : 'text-[var(--text-sub)] hover:bg-[var(--sidebar-surface)]'
            }`}
          >
            <List className="h-3.5 w-3.5" />
            리스트
          </button>
          <button
            onClick={() => setActiveTab('calendar')}
            className={`flex items-center gap-1.5 rounded-lg px-3 py-1.5 text-xs font-medium transition-colors ${
              activeTab === 'calendar'
                ? 'bg-[var(--brand)] text-white'
                : 'text-[var(--text-sub)] hover:bg-[var(--sidebar-surface)]'
            }`}
          >
            <CalendarDays className="h-3.5 w-3.5" />
            캘린더
          </button>
        </div>

        {/* 월 선택 */}
        <div className="flex items-center gap-1 rounded-xl border border-[var(--line)] bg-white px-2 py-1.5 shadow-sm">
          <button
            onClick={() => handleMonthChange(prevYearMonth(month))}
            className="rounded-lg p-1 hover:bg-[var(--sidebar-surface)]"
          >
            <ChevronLeft className="h-4 w-4 text-[var(--text-sub)]" />
          </button>
          <span className="min-w-[90px] text-center text-sm font-semibold text-[var(--text-main)]">
            {formatYearMonth(month)}
          </span>
          <button
            onClick={() => handleMonthChange(nextYearMonth(month))}
            disabled={!isCurrentOrPastMonth(nextYearMonth(month))}
            className="rounded-lg p-1 hover:bg-[var(--sidebar-surface)] disabled:opacity-30"
          >
            <ChevronRight className="h-4 w-4 text-[var(--text-sub)]" />
          </button>
        </div>

        {/* 검색 (리스트 전용) */}
        {activeTab === 'list' && (
          <div className="relative flex-1">
            <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-[var(--text-sub)]" />
            <input
              type="text"
              placeholder="가맹점 검색..."
              value={keyword}
              onChange={(e) => setKeyword(e.target.value)}
              className="w-full rounded-xl border border-[var(--line)] bg-white py-2 pl-9 pr-3 text-sm outline-none focus:border-[var(--brand)] focus:ring-1 focus:ring-[var(--brand)] shadow-sm"
            />
          </div>
        )}
      </div>

      {/* 카테고리 필터 (리스트 전용) */}
      {activeTab === 'list' && (
        <div className="flex gap-2 overflow-x-auto pb-1">
          {FILTER_CATEGORIES.map(({ id, label }) => (
            <button
              key={id}
              onClick={() => handleCategoryChange(id)}
              className={`shrink-0 rounded-full px-3 py-1.5 text-xs font-medium transition-colors ${
                selectedCategory === id
                  ? 'bg-[var(--brand)] text-white'
                  : 'bg-white border border-[var(--line)] text-[var(--text-sub)] hover:bg-[var(--sidebar-surface)]'
              }`}
            >
              {label}
            </button>
          ))}
        </div>
      )}

      {/* 리스트 뷰 */}
      {activeTab === 'list' && (
        <div className="rounded-2xl border border-[var(--line)] bg-white shadow-sm">
          {isLoading ? (
            <div className="space-y-3 p-4">
              {[...Array(6)].map((_, i) => (
                <div key={i} className="flex items-center gap-3">
                  <div className="h-10 w-10 animate-pulse rounded-xl bg-[var(--sidebar-surface)]" />
                  <div className="flex-1 space-y-1.5">
                    <div className="h-3.5 w-1/3 animate-pulse rounded bg-[var(--sidebar-surface)]" />
                    <div className="h-3 w-1/4 animate-pulse rounded bg-[var(--sidebar-surface)]" />
                  </div>
                  <div className="h-4 w-16 animate-pulse rounded bg-[var(--sidebar-surface)]" />
                </div>
              ))}
            </div>
          ) : filtered.length === 0 ? (
            <div className="flex h-40 flex-col items-center justify-center gap-2 text-[var(--text-sub)]">
              <Receipt className="h-8 w-8 opacity-30" strokeWidth={1.5} />
              <p className="text-sm">거래 내역이 없습니다</p>
            </div>
          ) : (
            <ul className="divide-y divide-[var(--line)]">
              {filtered.map((tx) => {
                const catName = getCategoryName(tx.categoryId);
                const catColor = getCategoryColor(catName);
                return (
                  <li key={tx.id} className="flex items-center gap-4 px-5 py-4">
                    <div className={`flex h-10 w-10 shrink-0 items-center justify-center rounded-xl text-xs font-bold ${catColor}`}>
                      {catName.slice(0, 2)}
                    </div>
                    <div className="min-w-0 flex-1">
                      <p className="truncate text-sm font-semibold text-[var(--text-main)]">
                        {tx.merchantName || '알 수 없음'}
                      </p>
                      <p className="text-xs text-[var(--text-sub)]">
                        {formatDate(tx.transactionDate)}
                        {tx.transactionTime ? ` ${formatTime(tx.transactionTime)}` : ''}
                        {' · '}
                        {tx.sourceType === 'CARD' ? '카드' : '계좌'}
                      </p>
                    </div>
                    <span className={`shrink-0 rounded-full px-2.5 py-1 text-xs font-medium ${catColor}`}>
                      {catName}
                    </span>
                    <span className="shrink-0 text-sm font-bold text-[var(--text-main)]">
                      {formatCurrency(tx.amount)}
                    </span>
                  </li>
                );
              })}
            </ul>
          )}

          {!isLoading && !keyword && data && data.pagination.totalPages > 1 && (
            <div className="flex items-center justify-between border-t border-[var(--line)] px-5 py-3">
              <span className="text-xs text-[var(--text-sub)]">
                총 {data.pagination.totalElements}건
              </span>
              <div className="flex items-center gap-2">
                <button
                  onClick={() => setPage((p) => p - 1)}
                  disabled={page <= 1}
                  className="rounded-lg border border-[var(--line)] px-3 py-1 text-xs disabled:opacity-30 hover:bg-[var(--sidebar-surface)]"
                >
                  이전
                </button>
                <span className="text-xs text-[var(--text-sub)]">
                  {page} / {data.pagination.totalPages}
                </span>
                <button
                  onClick={() => setPage((p) => p + 1)}
                  disabled={page >= data.pagination.totalPages}
                  className="rounded-lg border border-[var(--line)] px-3 py-1 text-xs disabled:opacity-30 hover:bg-[var(--sidebar-surface)]"
                >
                  다음
                </button>
              </div>
            </div>
          )}
        </div>
      )}

      {/* 캘린더 뷰 */}
      {activeTab === 'calendar' && (
        <div className="flex gap-5">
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
      )}
    </div>
  );
}
