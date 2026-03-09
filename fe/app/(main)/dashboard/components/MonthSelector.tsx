'use client';

import { ChevronLeft, ChevronRight } from 'lucide-react';
import { formatYearMonth, nextYearMonth, prevYearMonth, getCurrentYearMonth } from '@/app/lib/formatDate';

interface Props {
  month: string;
  onChange: (month: string) => void;
}

export default function MonthSelector({ month, onChange }: Props) {
  const current = getCurrentYearMonth();
  const isCurrentMonth = month >= current;

  return (
    <div className="flex items-center gap-2">
      <button
        onClick={() => onChange(prevYearMonth(month))}
        className="flex h-8 w-8 items-center justify-center rounded-lg border border-[var(--line)] bg-white text-[var(--text-sub)] hover:bg-[var(--sidebar-surface)]"
      >
        <ChevronLeft className="h-4 w-4" strokeWidth={2} />
      </button>
      <span className="min-w-[100px] text-center text-sm font-semibold text-[var(--text-main)]">
        {formatYearMonth(month)}
      </span>
      <button
        onClick={() => onChange(nextYearMonth(month))}
        disabled={isCurrentMonth}
        className="flex h-8 w-8 items-center justify-center rounded-lg border border-[var(--line)] bg-white text-[var(--text-sub)] hover:bg-[var(--sidebar-surface)] disabled:opacity-30"
      >
        <ChevronRight className="h-4 w-4" strokeWidth={2} />
      </button>
    </div>
  );
}
