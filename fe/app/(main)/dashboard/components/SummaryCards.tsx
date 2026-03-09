import { TrendingUp, TrendingDown, Minus, CreditCard, Tag } from 'lucide-react';
import { formatCurrency, formatChangePercent } from '@/app/lib/formatCurrency';
import type { DashboardSummary } from '@/app/types/dashboard';

interface Props {
  summary: DashboardSummary;
}

export default function SummaryCards({ summary }: Props) {
  const { totalSpent, changePercent, transactionCount, topCategory } = summary;

  const TrendIcon =
    changePercent > 0 ? TrendingUp : changePercent < 0 ? TrendingDown : Minus;
  const trendColor =
    changePercent > 0 ? 'text-red-500' : changePercent < 0 ? 'text-blue-500' : 'text-[var(--text-sub)]';

  const cards = [
    {
      label: '총 소비',
      value: formatCurrency(totalSpent),
      sub: '이번 달 전체',
      icon: CreditCard,
      iconBg: 'bg-[#edf2ff]',
      iconColor: 'text-[var(--brand)]',
    },
    {
      label: '전월 대비',
      value: formatChangePercent(changePercent),
      sub: `전월 ${formatCurrency(summary.prevMonthSpent)}`,
      icon: TrendIcon,
      iconBg: changePercent > 0 ? 'bg-red-50' : 'bg-blue-50',
      iconColor: trendColor,
    },
    {
      label: '결제 건수',
      value: `${transactionCount}건`,
      sub: `평균 ${transactionCount > 0 ? formatCurrency(Math.round(totalSpent / transactionCount)) : '0원'}/건`,
      icon: Tag,
      iconBg: 'bg-green-50',
      iconColor: 'text-green-600',
    },
    {
      label: '최다 카테고리',
      value: topCategory?.categoryName ?? '-',
      sub: topCategory ? `${formatCurrency(topCategory.amount)} (${topCategory.percent}%)` : '데이터 없음',
      icon: Tag,
      iconBg: 'bg-purple-50',
      iconColor: 'text-purple-600',
    },
  ];

  return (
    <div className="grid grid-cols-2 gap-3 md:grid-cols-4">
      {cards.map(({ label, value, sub, icon: Icon, iconBg, iconColor }) => (
        <div
          key={label}
          className="rounded-2xl border border-[var(--line)] bg-white p-4 shadow-sm"
        >
          <div className={`mb-3 inline-flex h-9 w-9 items-center justify-center rounded-xl ${iconBg}`}>
            <Icon className={`h-4 w-4 ${iconColor}`} strokeWidth={1.8} />
          </div>
          <p className="text-xs text-[var(--text-sub)]">{label}</p>
          <p className="mt-0.5 text-lg font-bold text-[var(--text-main)]">{value}</p>
          <p className="mt-0.5 text-xs text-[var(--text-sub)]">{sub}</p>
        </div>
      ))}
    </div>
  );
}
