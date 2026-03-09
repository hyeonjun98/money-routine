import { formatWon } from "./helpers";

interface SummaryCardsProps {
  overSpending: number;
  totalSpent: number;
  transactionCount: number;
  topCategory: string;
}

export default function SummaryCards({
  overSpending,
  totalSpent,
  transactionCount,
  topCategory,
}: SummaryCardsProps) {
  const cardClass = "rounded-[12px] bg-white px-4 py-3";

  return (
    <section className="grid grid-cols-2 gap-2.5 xl:grid-cols-4">
      <article className={cardClass}>
        <p className="text-[12px] text-[#6f7b90]">이번 달 총 소비</p>
        <p className="mt-1 text-[19px] font-semibold text-[#1e2839]">
          {formatWon(totalSpent)}
        </p>
      </article>
      <article className={cardClass}>
        <p className="text-[12px] text-[#6f7b90]">평균 초과 소비</p>
        <p className="mt-1 text-[19px] font-semibold text-[#3159d6]">
          {formatWon(overSpending)}
        </p>
      </article>
      <article className={cardClass}>
        <p className="text-[12px] text-[#6f7b90]">총 결제 건수</p>
        <p className="mt-1 text-[19px] font-semibold text-[#1e2839]">
          {transactionCount}건
        </p>
      </article>
      <article className={cardClass}>
        <p className="text-[12px] text-[#6f7b90]">최다 소비 카테고리</p>
        <p className="mt-1 text-[19px] font-semibold text-[#1e2839]">
          {topCategory}
        </p>
      </article>
    </section>
  );
}
