import type { MarketPulseItem } from "@/app/types/finance";
import { formatSignedPercent, trendTone } from "./helpers";

interface MarketPulseSectionProps {
  generatedAtLabel: string;
  marketPulse: MarketPulseItem[];
  monthLabel: string;
}

export default function MarketPulseSection({
  generatedAtLabel,
  marketPulse,
  monthLabel,
}: MarketPulseSectionProps) {
  return (
    <section className="rounded-[14px] bg-white px-4 py-4 md:px-5">
      <div className="flex flex-wrap items-center gap-2 text-[12px] text-[#667288]">
        <span className="h-2 w-2 rounded-full bg-[#2fa364]" />
        <span className="font-medium text-[#2a3241]">SSAFY 금융 Mock API 연동</span>
        <span className="text-[#a4adba]">•</span>
        <span>{monthLabel} 기준</span>
        <span className="text-[#a4adba]">•</span>
        <span>{generatedAtLabel} 업데이트</span>
      </div>

      <div className="mt-3 grid gap-2.5 sm:grid-cols-2 xl:grid-cols-5">
        {marketPulse.map((item) => (
          <article
            className="rounded-[10px] bg-[#f7f9fc] px-3 py-2.5"
            key={item.id}
          >
            <p className="text-[12px] text-[#76829a]">{item.label}</p>
            <p className="mt-1 text-[18px] font-semibold tracking-[-0.01em] text-[#1f2738]">
              {item.value}
            </p>
            <p className={`mt-1 text-[12px] font-semibold ${trendTone(item)}`}>
              {formatSignedPercent(item.delta)}
            </p>
            <p className="mt-1 text-[11px] text-[#8893a6]">{item.hint}</p>
          </article>
        ))}
      </div>
    </section>
  );
}
