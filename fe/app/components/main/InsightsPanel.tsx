import type { PatternInsight } from "@/app/types/finance";
import type { PeriodTab } from "./helpers";
import { PERIOD_TABS, formatWon, insightLabel, insightTone } from "./helpers";

interface InsightsPanelProps {
  insights: PatternInsight[];
  period: PeriodTab;
  trendMax: number;
  trendValues: number[];
  onPeriodChange: (period: PeriodTab) => void;
}

export default function InsightsPanel({
  insights,
  period,
  trendMax,
  trendValues,
  onPeriodChange,
}: InsightsPanelProps) {
  return (
    <article className="rounded-[14px] bg-white px-4 py-4 md:px-5">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <h3 className="text-[16px] font-semibold text-[#1f2839]">AI 분석 리포트</h3>

        <div className="rounded-full bg-[#f7f9fc] p-1">
          {PERIOD_TABS.map((tab) => (
            <button
              className={`rounded-[8px] px-3 py-1.5 text-[11px] font-medium ${
                period === tab
                  ? "bg-white text-[#1f2839]"
                  : "text-[#748096]"
              }`}
              key={tab}
              onClick={() => onPeriodChange(tab)}
              type="button"
            >
              {tab}
            </button>
          ))}
        </div>
      </div>

      <div className="mt-4 grid h-[84px] grid-cols-10 items-end gap-1">
        {trendValues.map((value, index) => {
          const ratio = Math.max(10, (value / trendMax) * 100);

          return (
            <div className="h-full" key={`${value}-${index}`}>
              <div
                className="h-full w-full rounded-t-[4px] bg-gradient-to-t from-[#4b6bd5] to-[#9bb0ee]"
                style={{ height: `${ratio}%` }}
              />
            </div>
          );
        })}
      </div>

      <p className="mt-2 text-[11px] text-[#7b8699]">
        최근 {trendValues.length}개 지점 소비 추이
      </p>

      <hr className="mt-3 border-0 border-t border-[#edf1f6]" />

      <ul className="mt-3 space-y-2">
        {insights.map((insight) => (
          <li
            className="rounded-[10px] bg-[#f7f9fc] px-3 py-2.5"
            key={insight.id}
          >
            <div className="flex items-center justify-between gap-2">
              <p className="text-[13px] font-semibold text-[#20293a]">{insight.title}</p>
              <span
                className={`rounded-full px-2 py-0.5 text-[10px] font-semibold ${insightTone(insight.level)}`}
              >
                {insightLabel(insight.level)}
              </span>
            </div>

            <p className="mt-1 text-[11px] leading-5 text-[#6f7a8e]">{insight.detail}</p>

            {insight.expectedSaving > 0 ? (
              <p className="mt-1 text-[11px] font-semibold text-[#3554b8]">
                개선 시 예상 절약 {formatWon(insight.expectedSaving)}
              </p>
            ) : null}
          </li>
        ))}
      </ul>
    </article>
  );
}
