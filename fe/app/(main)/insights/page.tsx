'use client';

import { useState, useMemo } from 'react';
import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  ResponsiveContainer,
  Cell,
  LineChart,
  Line,
  CartesianGrid,
  Legend,
} from 'recharts';
import { TrendingUp, Clock, BarChart2, ChevronLeft, ChevronRight } from 'lucide-react';
import { useDashboardHourly, useDashboardTrends } from '@/app/hooks/useDashboard';
import { formatCurrencyShort, formatCurrency } from '@/app/lib/formatCurrency';
import {
  formatYearMonth,
  getCurrentYearMonth,
  prevYearMonth,
  nextYearMonth,
  isCurrentOrPastMonth,
} from '@/app/lib/formatDate';

function InsightCard({
  icon: Icon,
  label,
  value,
  sub,
  accent = false,
}: {
  icon: React.ElementType;
  label: string;
  value: string;
  sub?: string;
  accent?: boolean;
}) {
  return (
    <div className={`rounded-2xl border p-5 shadow-sm ${accent ? 'border-[var(--brand)] bg-[#edf2ff]' : 'border-[var(--line)] bg-white'}`}>
      <div className="mb-3 inline-flex h-9 w-9 items-center justify-center rounded-xl bg-white shadow-sm">
        <Icon className="h-4 w-4 text-[var(--brand)]" strokeWidth={1.8} />
      </div>
      <p className="mb-0.5 text-xs text-[var(--text-sub)]">{label}</p>
      <p className={`text-lg font-bold ${accent ? 'text-[var(--brand)]' : 'text-[var(--text-main)]'}`}>
        {value}
      </p>
      {sub && <p className="mt-0.5 text-xs text-[var(--text-sub)]">{sub}</p>}
    </div>
  );
}

const CustomHourlyTooltip = ({ active, payload, label }: { active?: boolean; payload?: { value: number }[]; label?: number }) => {
  if (!active || !payload?.length) return null;
  return (
    <div className="rounded-xl border border-[var(--line)] bg-white px-3 py-2 shadow-md text-xs">
      <p className="font-semibold text-[var(--text-main)]">{label}시</p>
      <p className="text-[var(--brand)]">{formatCurrency(payload[0].value)}</p>
    </div>
  );
};

const CustomTrendTooltip = ({ active, payload, label }: { active?: boolean; payload?: { value: number }[]; label?: string }) => {
  if (!active || !payload?.length) return null;
  return (
    <div className="rounded-xl border border-[var(--line)] bg-white px-3 py-2 shadow-md text-xs">
      <p className="font-semibold text-[var(--text-main)]">{label}</p>
      <p className="text-[var(--brand)]">{formatCurrency(payload[0].value)}</p>
    </div>
  );
};

export default function InsightsPage() {
  const [month, setMonth] = useState(getCurrentYearMonth());
  const { data: hourlyData, isLoading: loadingHourly } = useDashboardHourly(month);
  const { data: trendsData, isLoading: loadingTrends } = useDashboardTrends(6);

  const peakHour = useMemo(() => {
    if (!hourlyData?.hourly.length) return null;
    return hourlyData.hourly.reduce((max, cur) => (cur.amount > max.amount ? cur : max));
  }, [hourlyData]);

  const totalSpentThisMonth = useMemo(() => {
    if (!hourlyData?.hourly.length) return 0;
    return hourlyData.hourly.reduce((sum, h) => sum + h.amount, 0);
  }, [hourlyData]);

  const hourlyChartData = useMemo(
    () =>
      Array.from({ length: 24 }, (_, i) => {
        const found = hourlyData?.hourly.find((h) => h.hour === i);
        return { hour: i, amount: found?.amount ?? 0, count: found?.count ?? 0 };
      }),
    [hourlyData]
  );

  const trendChartData = useMemo(
    () =>
      trendsData?.trends.map((t) => ({
        month: t.month.slice(5) + '월',
        amount: t.totalSpent,
        count: t.transactionCount,
      })) ?? [],
    [trendsData]
  );

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-xl font-bold text-[var(--text-main)]">소비 인사이트</h1>
        <p className="text-sm text-[var(--text-sub)]">나의 소비 패턴을 다각도로 분석합니다.</p>
      </div>

      {/* 월 선택 */}
      <div className="flex items-center gap-1 rounded-xl border border-[var(--line)] bg-white px-2 py-1.5 shadow-sm w-fit">
        <button
          onClick={() => setMonth(prevYearMonth(month))}
          className="rounded-lg p-1 hover:bg-[var(--sidebar-surface)]"
        >
          <ChevronLeft className="h-4 w-4 text-[var(--text-sub)]" />
        </button>
        <span className="min-w-[100px] text-center text-sm font-semibold text-[var(--text-main)]">
          {formatYearMonth(month)}
        </span>
        <button
          onClick={() => setMonth(nextYearMonth(month))}
          disabled={!isCurrentOrPastMonth(nextYearMonth(month))}
          className="rounded-lg p-1 hover:bg-[var(--sidebar-surface)] disabled:opacity-30"
        >
          <ChevronRight className="h-4 w-4 text-[var(--text-sub)]" />
        </button>
      </div>

      {/* 인사이트 카드 */}
      <div className="grid grid-cols-2 gap-4 md:grid-cols-2">
        <InsightCard
          icon={Clock}
          label="소비 피크 시간대"
          value={peakHour ? `${peakHour.hour}시` : '-'}
          sub={peakHour ? `${formatCurrencyShort(peakHour.amount)} 지출` : undefined}
          accent
        />
        <InsightCard
          icon={BarChart2}
          label="이달 총 지출"
          value={totalSpentThisMonth ? formatCurrencyShort(totalSpentThisMonth) : '-'}
          sub={`${hourlyData?.hourly.reduce((s, h) => s + h.count, 0) ?? 0}건 거래`}
        />
      </div>

      {/* 시간대별 소비 차트 */}
      <div className="rounded-2xl border border-[var(--line)] bg-white p-5 shadow-sm">
        <div className="mb-4 flex items-center gap-2">
          <Clock className="h-4 w-4 text-[var(--brand)]" strokeWidth={1.8} />
          <h2 className="text-sm font-bold text-[var(--text-main)]">시간대별 소비 분포</h2>
        </div>
        {loadingHourly ? (
          <div className="flex h-48 items-center justify-center">
            <div className="h-6 w-6 animate-spin rounded-full border-2 border-[var(--brand)] border-t-transparent" />
          </div>
        ) : (
          <ResponsiveContainer width="100%" height={200}>
            <BarChart data={hourlyChartData} margin={{ top: 4, right: 4, bottom: 4, left: 0 }}>
              <XAxis
                dataKey="hour"
                tickFormatter={(v) => `${v}시`}
                tick={{ fontSize: 10, fill: 'var(--text-sub)' }}
                interval={3}
                axisLine={false}
                tickLine={false}
              />
              <YAxis hide />
              <Tooltip content={<CustomHourlyTooltip />} />
              <Bar dataKey="amount" radius={[4, 4, 0, 0]}>
                {hourlyChartData.map((entry, idx) => (
                  <Cell
                    key={idx}
                    fill={peakHour && entry.hour === peakHour.hour ? '#3182f6' : '#bfdbfe'}
                  />
                ))}
              </Bar>
            </BarChart>
          </ResponsiveContainer>
        )}
        {peakHour && (
          <p className="mt-2 text-xs text-[var(--text-sub)]">
            <span className="font-semibold text-[var(--brand)]">{peakHour.hour}시</span>가 소비가 가장 많은 시간대입니다.
          </p>
        )}
      </div>

      {/* 월별 소비 추이 차트 */}
      <div className="rounded-2xl border border-[var(--line)] bg-white p-5 shadow-sm">
        <div className="mb-4 flex items-center gap-2">
          <TrendingUp className="h-4 w-4 text-[var(--brand)]" strokeWidth={1.8} />
          <h2 className="text-sm font-bold text-[var(--text-main)]">최근 6개월 소비 추이</h2>
        </div>
        {loadingTrends ? (
          <div className="flex h-48 items-center justify-center">
            <div className="h-6 w-6 animate-spin rounded-full border-2 border-[var(--brand)] border-t-transparent" />
          </div>
        ) : (
          <ResponsiveContainer width="100%" height={200}>
            <LineChart data={trendChartData} margin={{ top: 4, right: 12, bottom: 4, left: 0 }}>
              <CartesianGrid strokeDasharray="3 3" stroke="var(--line)" />
              <XAxis
                dataKey="month"
                tick={{ fontSize: 10, fill: 'var(--text-sub)' }}
                axisLine={false}
                tickLine={false}
              />
              <YAxis
                tickFormatter={(v) => formatCurrencyShort(v)}
                tick={{ fontSize: 10, fill: 'var(--text-sub)' }}
                axisLine={false}
                tickLine={false}
                width={60}
              />
              <Tooltip content={<CustomTrendTooltip />} />
              <Line
                type="monotone"
                dataKey="amount"
                stroke="#3182f6"
                strokeWidth={2.5}
                dot={{ fill: '#3182f6', r: 4 }}
                activeDot={{ r: 6 }}
              />
            </LineChart>
          </ResponsiveContainer>
        )}
      </div>
    </div>
  );
}
