'use client';

import { useState, useMemo } from 'react';
import { Search, ChevronLeft, ChevronRight, Receipt } from 'lucide-react';
import { useDashboardTransactions } from '@/app/hooks/useDashboard';
import { formatCurrency } from '@/app/lib/formatCurrency';
import { formatYearMonth, formatDate, formatTime, getCurrentYearMonth, prevYearMonth, nextYearMonth, isCurrentOrPastMonth } from '@/app/lib/formatDate';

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

function getCategoryName(categoryId: string | null): string {
  if (!categoryId) return '기타';
  return CATEGORY_MAP[categoryId] ?? '기타';
}

function getCategoryColor(name: string): string {
  return CATEGORY_COLORS[name] ?? CATEGORY_COLORS['기타'];
}

export default function TransactionsPage() {
  const [month, setMonth] = useState(getCurrentYearMonth());
  const [selectedCategory, setSelectedCategory] = useState('all');
  const [keyword, setKeyword] = useState('');
  const [page, setPage] = useState(1);

  const { data, isLoading } = useDashboardTransactions(month, selectedCategory, page, 20);

  const filtered = useMemo(() => {
    if (!data?.transactions) return [];
    if (!keyword.trim()) return data.transactions;
    return data.transactions.filter((tx) =>
      (tx.merchantName ?? '').toLowerCase().includes(keyword.trim().toLowerCase())
    );
  }, [data?.transactions, keyword]);

  const handleCategoryChange = (cat: string) => {
    setSelectedCategory(cat);
    setPage(1);
  };

  const handleMonthChange = (next: string) => {
    setMonth(next);
    setPage(1);
    setKeyword('');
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

        {/* 검색 */}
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
      </div>

      {/* 카테고리 필터 */}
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

      {/* 거래 목록 */}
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
                  {/* 카테고리 아이콘 */}
                  <div className={`flex h-10 w-10 shrink-0 items-center justify-center rounded-xl text-xs font-bold ${catColor}`}>
                    {catName.slice(0, 2)}
                  </div>

                  {/* 정보 */}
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

                  {/* 카테고리 뱃지 */}
                  <span className={`shrink-0 rounded-full px-2.5 py-1 text-xs font-medium ${catColor}`}>
                    {catName}
                  </span>

                  {/* 금액 */}
                  <span className="shrink-0 text-sm font-bold text-[var(--text-main)]">
                    {formatCurrency(tx.amount)}
                  </span>
                </li>
              );
            })}
          </ul>
        )}

        {/* 페이지네이션 */}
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
    </div>
  );
}
