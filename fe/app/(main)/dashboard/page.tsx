'use client';

import { useState, useMemo } from 'react';
import Link from 'next/link';
import { ChevronRight } from 'lucide-react';
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, Cell } from 'recharts';
import MonthSelector from './components/MonthSelector';
import SummaryCards from './components/SummaryCards';
import CategoryChart from './components/CategoryChart';
import TrendChart from './components/TrendChart';
import {
  useDashboardSummary,
  useDashboardTransactions,
  useDashboardTrends,
  useDashboardHourly,
} from '@/app/hooks/useDashboard';
import { getCurrentYearMonth, formatYearMonth, formatDate, formatTime } from '@/app/lib/formatDate';
import { formatCurrency } from '@/app/lib/formatCurrency';

const CATEGORY_ID_MAP: Record<string, string> = {
  'CG-3fa85f6425e811e': '주유',
  'CG-4fa85f6425ad1d3': '대형마트',
  'CG-4fa85f6455cad4a': '교통',
  'CG-6dd85f6425ez11o': '교육/육아',
  'CG-7fa85f6425bc311': '통신',
  'CG-8fa85f6425e1123': '해외',
  'CG-9ca85f66311a23d': '생활',
};

function getCategoryName(id: string | null) {
  if (!id) return '기타';
  return CATEGORY_ID_MAP[id] ?? '기타';
}

const HourlyTooltip = ({
  active,
  payload,
  label,
}: {
  active?: boolean;
  payload?: { value: number }[];
  label?: number;
}) => {
  if (!active || !payload?.length) return null;
  return (
    <div className="rounded-xl border border-[var(--line)] bg-white px-3 py-1.5 shadow-md text-xs">
      <p className="font-semibold text-[var(--text-main)]">{label}시</p>
      <p className="text-[var(--brand)]">{formatCurrency(payload[0].value)}</p>
    </div>
  );
};

export default function DashboardPage() {
  const [month, setMonth] = useState(getCurrentYearMonth());

  const { data: summary, isLoading: summaryLoading } = useDashboardSummary(month);
  const { data: trendsData } = useDashboardTrends(6);
  const { data: hourlyData } = useDashboardHourly(month);
  const { data: recentTx } = useDashboardTransactions(month, 'all', 1, 5);

  const hourlyChartData = useMemo(
    () =>
      Array.from({ length: 24 }, (_, i) => {
        const found = hourlyData?.hourly.find((h) => h.hour === i);
        return { hour: i, amount: found?.amount ?? 0 };
      }),
    [hourlyData]
  );

  const peakHour = useMemo(() => {
    if (!hourlyData?.hourly.length) return null;
    return hourlyData.hourly.reduce((max, cur) => (cur.amount > max.amount ? cur : max));
  }, [hourlyData]);

  return (
    <div className="space-y-5">
      {/* 상단 바 */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-xl font-bold text-[var(--text-main)]">소비 대시보드</h1>
          <p className="text-sm text-[var(--text-sub)]">{formatYearMonth(month)} 소비 현황입니다.</p>
        </div>
        <MonthSelector month={month} onChange={setMonth} />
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

      {/* 시간대별 소비 */}
      <div className="rounded-2xl border border-[var(--line)] bg-white p-5 shadow-sm">
        <div className="mb-3 flex items-center justify-between">
          <h2 className="text-sm font-bold text-[var(--text-main)]">시간대별 소비 분포</h2>
          {peakHour && (
            <span className="text-xs text-[var(--text-sub)]">
              피크 시간대:{' '}
              <span className="font-semibold text-[var(--brand)]">{peakHour.hour}시</span>
            </span>
          )}
        </div>
        <ResponsiveContainer width="100%" height={100}>
          <BarChart data={hourlyChartData} margin={{ top: 2, right: 4, bottom: 2, left: 0 }}>
            <XAxis
              dataKey="hour"
              tickFormatter={(v) => `${v}시`}
              tick={{ fontSize: 9, fill: 'var(--text-sub)' }}
              interval={3}
              axisLine={false}
              tickLine={false}
            />
            <YAxis hide />
            <Tooltip content={<HourlyTooltip />} />
            <Bar dataKey="amount" radius={[3, 3, 0, 0]}>
              {hourlyChartData.map((entry, idx) => (
                <Cell
                  key={idx}
                  fill={peakHour && entry.hour === peakHour.hour ? '#3182f6' : '#bfdbfe'}
                />
              ))}
            </Bar>
          </BarChart>
        </ResponsiveContainer>
      </div>

      {/* 최근 거래내역 */}
      <div className="rounded-2xl border border-[var(--line)] bg-white shadow-sm">
        <div className="flex items-center justify-between border-b border-[var(--line)] px-5 py-3">
          <h2 className="text-sm font-bold text-[var(--text-main)]">최근 거래내역</h2>
          <Link
            href="/transactions"
            className="flex items-center gap-0.5 text-xs text-[var(--brand)] hover:opacity-70"
          >
            전체 보기 <ChevronRight className="h-3.5 w-3.5" />
          </Link>
        </div>

        {!recentTx ? (
          <div className="space-y-3 p-4">
            {[...Array(5)].map((_, i) => (
              <div key={i} className="flex items-center gap-3">
                <div className="h-8 w-8 animate-pulse rounded-lg bg-[var(--sidebar-surface)]" />
                <div className="flex-1 space-y-1.5">
                  <div className="h-3 w-1/3 animate-pulse rounded bg-[var(--sidebar-surface)]" />
                  <div className="h-2.5 w-1/4 animate-pulse rounded bg-[var(--sidebar-surface)]" />
                </div>
                <div className="h-3.5 w-14 animate-pulse rounded bg-[var(--sidebar-surface)]" />
              </div>
            ))}
          </div>
        ) : recentTx.transactions.length === 0 ? (
          <div className="flex h-24 items-center justify-center text-sm text-[var(--text-sub)]">
            거래 내역이 없습니다
          </div>
        ) : (
          <ul className="divide-y divide-[var(--line)]">
            {recentTx.transactions.map((tx) => (
              <li key={tx.id} className="flex items-center gap-4 px-5 py-3">
                <div className="flex h-8 w-8 shrink-0 items-center justify-center rounded-lg bg-[#edf2ff] text-[9px] font-bold text-[var(--brand)]">
                  {getCategoryName(tx.categoryId).slice(0, 2)}
                </div>
                <div className="min-w-0 flex-1">
                  <p className="truncate text-sm font-medium text-[var(--text-main)]">
                    {tx.merchantName || '알 수 없음'}
                  </p>
                  <p className="text-xs text-[var(--text-sub)]">
                    {formatDate(tx.transactionDate)}
                    {tx.transactionTime ? ` · ${formatTime(tx.transactionTime)}` : ''}
                  </p>
                </div>
                <span className="shrink-0 text-sm font-semibold text-[var(--text-main)]">
                  {formatCurrency(tx.amount)}
                </span>
              </li>
            ))}
          </ul>
        )}
      </div>
    </div>
  );
}
