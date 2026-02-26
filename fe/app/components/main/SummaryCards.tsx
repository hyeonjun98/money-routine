import { formatWon } from "./helpers";

interface SummaryCardsProps {
  challengeExpectedSaving: number;
  potentialSavings: number;
  subscriptionCost: number;
  totalSpent: number;
}

export default function SummaryCards({
  challengeExpectedSaving,
  potentialSavings,
  subscriptionCost,
  totalSpent,
}: SummaryCardsProps) {
  const cardClass = "rounded-[12px] bg-white px-4 py-3";

  return (
    <section className="grid grid-cols-2 gap-2.5 xl:grid-cols-4">
      <article className={cardClass}>
        <p className="text-[12px] text-[#6f7b90]">이번 달 총 결제</p>
        <p className="mt-1 text-[19px] font-semibold text-[#1e2839]">
          {formatWon(totalSpent)}
        </p>
      </article>
      <article className={cardClass}>
        <p className="text-[12px] text-[#6f7b90]">이번 달 절약 가능</p>
        <p className="mt-1 text-[19px] font-semibold text-[#3159d6]">
          {formatWon(potentialSavings)}
        </p>
      </article>
      <article className={cardClass}>
        <p className="text-[12px] text-[#6f7b90]">구독 고정비</p>
        <p className="mt-1 text-[19px] font-semibold text-[#1e2839]">
          {formatWon(subscriptionCost)}
        </p>
      </article>
      <article className={cardClass}>
        <p className="text-[12px] text-[#6f7b90]">자동 절약 챌린지 예상</p>
        <p className="mt-1 text-[19px] font-semibold text-[#1e2839]">
          {formatWon(challengeExpectedSaving)}
        </p>
      </article>
    </section>
  );
}
