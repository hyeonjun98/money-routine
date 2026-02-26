import type { SpendingItem } from "@/app/types/finance";
import { formatShortDate, formatWon, getSavingOpportunity } from "./helpers";

interface SelectedSpendingPanelProps {
  allSpendings: SpendingItem[];
  linkedAssetLabel?: string;
  spending: SpendingItem | null;
}

function gapTone(gap: number): string {
  if (gap > 0) {
    return "text-[#bc4b43]";
  }

  if (gap < 0) {
    return "text-[#2c7a57]";
  }

  return "text-[#5f6b80]";
}

function gapLabel(gap: number): string {
  if (gap > 0) {
    return `평균 대비 ${formatWon(gap)} 높게 결제`;
  }

  if (gap < 0) {
    return `평균 대비 ${formatWon(Math.abs(gap))} 절약`;
  }

  return "평균과 동일한 가격";
}

export default function SelectedSpendingPanel({
  allSpendings,
  linkedAssetLabel,
  spending,
}: SelectedSpendingPanelProps) {
  if (!spending) {
    return (
      <article className="rounded-[14px] bg-white px-4 py-4 md:px-5">
        <h3 className="text-[16px] font-semibold text-[#1f2839]">선택 소비 분석</h3>
        <p className="mt-2 text-[12px] leading-6 text-[#6f7b90]">
          분석할 소비 항목이 없습니다.
        </p>
      </article>
    );
  }

  const gap = spending.paidAmount - spending.averagePrice;
  const gapPercent =
    spending.averagePrice > 0 ? (gap / spending.averagePrice) * 100 : 0;
  const sameCategorySpendings = allSpendings.filter(
    (item) => item.category === spending.category,
  );
  const categoryAveragePaid =
    sameCategorySpendings.length > 0
      ? Math.round(
          sameCategorySpendings.reduce(
            (sum, item) => sum + item.paidAmount,
            0,
          ) / sameCategorySpendings.length,
        )
      : spending.paidAmount;
  const categoryAverageSaving =
    sameCategorySpendings.length > 0
      ? Math.round(
          sameCategorySpendings.reduce(
            (sum, item) => sum + getSavingOpportunity(item),
            0,
          ) / sameCategorySpendings.length,
        )
      : getSavingOpportunity(spending);
  const savingRank =
    [...sameCategorySpendings]
      .sort(
        (left, right) =>
          getSavingOpportunity(right) - getSavingOpportunity(left),
      )
      .findIndex((item) => item.id === spending.id) + 1;
  const savingRankLabel =
    savingRank > 0
      ? `${savingRank}/${sameCategorySpendings.length}`
      : `1/${Math.max(1, sameCategorySpendings.length)}`;

  const recommendations =
    gap > 0
      ? [
          `같은 카테고리 평균 결제(${formatWon(categoryAveragePaid)})보다 높아 재구매 전 가격 비교가 필요합니다.`,
          spending.isRecurring
            ? "반복 결제 항목이라 누적 지출 영향이 큽니다. 다음 결제일 전 대체 서비스/요금제를 점검하세요."
            : "일회성 결제라 다음 구매 전 2~3개 판매처만 비교해도 즉시 절감 가능합니다.",
        ]
      : [
          "현재 결제는 평균가 대비 양호합니다. 동일 결제 패턴을 유지해도 됩니다.",
          spending.isRecurring
            ? "반복 결제 항목이므로 다음 결제일 리마인드만 유지해도 누수 방어에 유리합니다."
            : "비반복 결제 항목입니다. 동일 카테고리에서 고가 결제 건을 우선 점검해보세요.",
        ];

  return (
    <article className="rounded-[14px] bg-white px-4 py-4 md:px-5">
      <div className="flex items-start justify-between gap-3">
        <div>
          <h3 className="text-[16px] font-semibold text-[#1f2839]">선택 소비 분석</h3>
          <p className="mt-1 text-[12px] text-[#6f7b90]">
            {formatShortDate(spending.date)} · {spending.category}
          </p>
        </div>
        <span className="rounded-full bg-[#f3f6fb] px-2.5 py-1 text-[11px] font-semibold text-[#59667d]">
          {spending.isRecurring ? "반복 결제" : "일회성 결제"}
        </span>
      </div>

      <div className="mt-3 rounded-[12px] border border-[#e7edf7] bg-[#f8faff] p-3">
        <p className="text-[13px] font-semibold text-[#1f2839]">{spending.merchant}</p>
        <p className="mt-1 text-[11px] leading-5 text-[#667389]">
          {spending.note ?? "참고 메모 없음"}
        </p>
      </div>

      <div className="mt-3 grid gap-2 sm:grid-cols-2">
        <div className="rounded-[10px] bg-[#f7f9fc] p-3">
          <p className="text-[11px] text-[#728096]">실결제 금액</p>
          <p className="mt-1 text-[18px] font-semibold text-[#1f2839]">
            {formatWon(spending.paidAmount)}
          </p>
        </div>
        <div className="rounded-[10px] bg-[#f7f9fc] p-3">
          <p className="text-[11px] text-[#728096]">평균가 대비</p>
          <p className={`mt-1 text-[15px] font-semibold ${gapTone(gap)}`}>
            {gapLabel(gap)}
          </p>
          <p className="mt-1 text-[11px] text-[#728096]">
            편차 {Math.abs(gapPercent).toFixed(1)}%
          </p>
        </div>
      </div>

      <div className="mt-3 grid gap-2 sm:grid-cols-2">
        <div className="rounded-[10px] border border-[#edf1f6] px-3 py-2.5">
          <p className="text-[11px] text-[#7a879b]">카테고리 평균 결제</p>
          <p className="mt-1 text-[13px] font-semibold text-[#1f2839]">
            {formatWon(categoryAveragePaid)}
          </p>
        </div>
        <div className="rounded-[10px] border border-[#edf1f6] px-3 py-2.5">
          <p className="text-[11px] text-[#7a879b]">절약 기회 순위</p>
          <p className="mt-1 text-[13px] font-semibold text-[#1f2839]">
            {savingRankLabel}
          </p>
        </div>
        <div className="rounded-[10px] border border-[#edf1f6] px-3 py-2.5">
          <p className="text-[11px] text-[#7a879b]">카테고리 평균 절약 기회</p>
          <p className="mt-1 text-[13px] font-semibold text-[#1f2839]">
            {formatWon(categoryAverageSaving)}
          </p>
        </div>
        <div className="rounded-[10px] border border-[#edf1f6] px-3 py-2.5">
          <p className="text-[11px] text-[#7a879b]">결제 수단</p>
          <p className="mt-1 text-[13px] font-semibold text-[#1f2839]">
            {linkedAssetLabel ?? spending.paymentMethod}
          </p>
        </div>
      </div>

      <hr className="mt-3 border-0 border-t border-[#edf1f6]" />

      <div className="mt-3 space-y-2">
        {recommendations.map((recommendation) => (
          <p
            className="rounded-[10px] bg-[#f7f9fc] px-3 py-2 text-[12px] leading-6 text-[#495774]"
            key={recommendation}
          >
            {recommendation}
          </p>
        ))}
      </div>
    </article>
  );
}
