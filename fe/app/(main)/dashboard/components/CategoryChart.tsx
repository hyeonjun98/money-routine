'use client';

import { PieChart, Pie, Cell, Tooltip, ResponsiveContainer, Legend } from 'recharts';
import { formatCurrency } from '@/app/lib/formatCurrency';
import type { CategorySummary } from '@/app/types/dashboard';

interface Props {
  data: CategorySummary[];
}

const COLORS = ['#3182f6', '#22c55e', '#f59e0b', '#ef4444', '#8b5cf6', '#ec4899', '#14b8a6'];

export default function CategoryChart({ data }: Props) {
  if (data.length === 0) {
    return (
      <div className="flex h-64 items-center justify-center text-sm text-[var(--text-sub)]">
        데이터가 없습니다
      </div>
    );
  }

  const chartData = data.map((item) => ({
    name: item.categoryName,
    value: item.amount,
    percent: item.percent,
  }));

  const formatTooltipValue = (value: number | string | undefined) => {
    const amount = typeof value === 'number' ? value : Number(value ?? 0);
    return [formatCurrency(Number.isFinite(amount) ? amount : 0), '소비 금액'];
  };

  return (
    <div className="h-64">
      <ResponsiveContainer width="100%" height="100%">
        <PieChart>
          <Pie
            data={chartData}
            cx="50%"
            cy="50%"
            innerRadius={55}
            outerRadius={80}
            paddingAngle={2}
            dataKey="value"
          >
            {chartData.map((_, index) => (
              <Cell key={index} fill={COLORS[index % COLORS.length]} />
            ))}
          </Pie>
          <Tooltip
            formatter={(value: number | undefined) => [formatCurrency(value ?? 0), '소비 금액']}
            contentStyle={{ borderRadius: '8px', border: '1px solid #e5ebf4', fontSize: '12px' }}
          />
          <Legend
            formatter={(value) => (
              <span style={{ fontSize: '11px', color: '#6f7a8e' }}>{value}</span>
            )}
          />
        </PieChart>
      </ResponsiveContainer>
    </div>
  );
}
