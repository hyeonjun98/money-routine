import { formatWon } from "./helpers";

interface SpendingSummaryPanelProps {
  totalSpent: number;
  transactionCount: number;
  topCategory: string;
  topCategoryAmount: number;
}

export default function SpendingSummaryPanel({
  totalSpent,
  transactionCount,
  topCategory,
  topCategoryAmount,
}: SpendingSummaryPanelProps) {
  return (
    <article className="rounded-[14px] bg-white px-4 py-4 md:px-5">
      <h3 className="text-[16px] font-semibold text-[#1f2839]">이번 달 소비 요약</h3>
      <p className="mt-1 text-[11px] text-[#738095]">
        주요 소비 지표를 한눈에 확인합니다.
      </p>

      <hr className="mt-3 border-0 border-t border-[#edf1f6]" />

      <div className="mt-3 space-y-2">
        <div className="rounded-[10px] bg-[#f7f9fc] p-3">
          <p className="text-[11px] text-[#6f7a8e]">총 소비 금액</p>
          <p className="mt-1 text-[18px] font-semibold text-[#1f2839]">
            {formatWon(totalSpent)}
          </p>
        </div>

        <div className="rounded-[10px] bg-[#f7f9fc] p-3">
          <div className="flex items-center justify-between text-[11px] text-[#6f7a8e]">
            <span>결제 건수</span>
            <span className="font-semibold text-[#1f2839]">{transactionCount}건</span>
          </div>
        </div>

        <div className="rounded-[10px] bg-[#f7f9fc] p-3">
          <p className="text-[11px] text-[#6f7a8e]">최다 소비 카테고리</p>
          <div className="mt-1 flex items-center justify-between">
            <span className="text-[13px] font-semibold text-[#1f2839]">{topCategory}</span>
            <span className="text-[11px] text-[#3554b8]">{formatWon(topCategoryAmount)}</span>
          </div>
        </div>
      </div>
    </article>
  );
}
