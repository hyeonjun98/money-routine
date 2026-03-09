'use client';

import { formatCurrency } from '@/app/lib/formatCurrency';
import { formatDate, formatTime } from '@/app/lib/formatDate';
import type { CategorySummary, TransactionItem } from '@/app/types/dashboard';

interface Props {
  transactions: TransactionItem[];
  categories: CategorySummary[];
  selectedCategory: string;
  onCategoryChange: (category: string) => void;
  page: number;
  totalPages: number;
  onPageChange: (page: number) => void;
}

const CATEGORY_ID_MAP: Record<string, string> = {
  'CG-3fa85f6425e811e': '주유',
  'CG-4fa85f6425ad1d3': '대형마트',
  'CG-4fa85f6455cad4a': '교통',
  'CG-6dd85f6425ez11o': '교육/육아',
  'CG-7fa85f6425bc311': '통신',
  'CG-8fa85f6425e1123': '해외',
  'CG-9ca85f66311a23d': '생활',
};

function getCategoryName(categoryId: string | null): string {
  if (!categoryId) return '기타';
  return CATEGORY_ID_MAP[categoryId] ?? '기타';
}

export default function TransactionList({
  transactions,
  categories,
  selectedCategory,
  onCategoryChange,
  page,
  totalPages,
  onPageChange,
}: Props) {
  const filterOptions = [
    { id: 'all', name: '전체' },
    ...categories.map((c) => ({ id: c.categoryId, name: c.categoryName })),
  ];

  return (
    <div className="rounded-2xl border border-[var(--line)] bg-white shadow-sm">
      {/* 카테고리 필터 */}
      <div className="flex gap-2 overflow-x-auto border-b border-[var(--line)] px-4 py-3">
        {filterOptions.map(({ id, name }) => (
          <button
            key={id}
            onClick={() => onCategoryChange(id)}
            className={`shrink-0 rounded-full px-3 py-1 text-xs font-medium transition-colors ${
              selectedCategory === id
                ? 'bg-[var(--brand)] text-white'
                : 'bg-[var(--sidebar-surface)] text-[var(--text-sub)] hover:bg-[var(--line)]'
            }`}
          >
            {name}
          </button>
        ))}
      </div>

      {/* 테이블 헤더 */}
      <div className="grid grid-cols-[1fr_auto_auto] gap-3 border-b border-[var(--line)] px-4 py-2 text-xs text-[var(--text-sub)]">
        <span>가맹점</span>
        <span>카테고리</span>
        <span className="text-right">금액</span>
      </div>

      {/* 거래 목록 */}
      {transactions.length === 0 ? (
        <div className="flex h-32 items-center justify-center text-sm text-[var(--text-sub)]">
          거래 내역이 없습니다
        </div>
      ) : (
        <ul className="divide-y divide-[var(--line)]">
          {transactions.map((tx) => (
            <li key={tx.id} className="grid grid-cols-[1fr_auto_auto] items-center gap-3 px-4 py-3">
              <div className="min-w-0">
                <p className="truncate text-sm font-medium text-[var(--text-main)]">
                  {tx.merchantName || '알 수 없음'}
                </p>
                <p className="text-xs text-[var(--text-sub)]">
                  {formatDate(tx.transactionDate)} {tx.transactionTime ? formatTime(tx.transactionTime) : ''}
                  {' · '}{tx.sourceType === 'CARD' ? '카드' : '계좌'}
                </p>
              </div>
              <span className="shrink-0 rounded-full bg-[var(--sidebar-surface)] px-2 py-0.5 text-xs text-[var(--text-sub)]">
                {getCategoryName(tx.categoryId)}
              </span>
              <span className="shrink-0 text-sm font-semibold text-[var(--text-main)]">
                {formatCurrency(tx.amount)}
              </span>
            </li>
          ))}
        </ul>
      )}

      {/* 페이지네이션 */}
      {totalPages > 1 && (
        <div className="flex items-center justify-center gap-2 border-t border-[var(--line)] px-4 py-3">
          <button
            onClick={() => onPageChange(page - 1)}
            disabled={page <= 1}
            className="rounded-lg border border-[var(--line)] px-3 py-1 text-xs disabled:opacity-30 hover:bg-[var(--sidebar-surface)]"
          >
            이전
          </button>
          <span className="text-xs text-[var(--text-sub)]">{page} / {totalPages}</span>
          <button
            onClick={() => onPageChange(page + 1)}
            disabled={page >= totalPages}
            className="rounded-lg border border-[var(--line)] px-3 py-1 text-xs disabled:opacity-30 hover:bg-[var(--sidebar-surface)]"
          >
            다음
          </button>
        </div>
      )}
    </div>
  );
}
