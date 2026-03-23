'use client';

import {
  BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid,
} from 'recharts';
import { formatCurrencyShort, formatCurrency } from '@/app/lib/formatCurrency';
import type { MonthlyTrend } from '@/app/types/dashboard';

interface Props {
  trends: MonthlyTrend[];
}

export default function TrendChart({ trends }: Props) {
  if (trends.length === 0) {
    return (
      <div className="flex h-64 items-center justify-center text-sm text-[var(--text-sub)]">
        데이터가 없습니다
      </div>
    );
  }

  const chartData = trends.map((t) => ({
    month: t.month.slice(5), // "MM"만
    amount: t.totalSpent,
    count: t.transactionCount,
  }));

  const formatTooltipValue = (value: number | string | undefined) => {
    const amount = typeof value === 'number' ? value : Number(value ?? 0);
    return [formatCurrency(Number.isFinite(amount) ? amount : 0), '소비 금액'];
  };

  return (
    <div className="h-64">
      <ResponsiveContainer width="100%" height="100%">
        <BarChart data={chartData} margin={{ top: 4, right: 8, left: -10, bottom: 0 }}>
          <CartesianGrid strokeDasharray="3 3" stroke="#f0f2f5" vertical={false} />
          <XAxis
            dataKey="month"
            tick={{ fontSize: 11, fill: '#6f7a8e' }}
            axisLine={false}
            tickLine={false}
          />
          <YAxis
            tick={{ fontSize: 11, fill: '#6f7a8e' }}
            axisLine={false}
            tickLine={false}
            tickFormatter={(v) => formatCurrencyShort(v).replace('원', '')}
          />
          <Tooltip
            formatter={(value: number | undefined) => [formatCurrency(value ?? 0), '소비 금액']}
            contentStyle={{ borderRadius: '8px', border: '1px solid #e5ebf4', fontSize: '12px' }}
          />
          <Bar dataKey="amount" fill="#3182f6" radius={[4, 4, 0, 0]} />
        </BarChart>
      </ResponsiveContainer>
    </div>
  );
}
