import type { PriceWatchItem } from "@/app/types/finance";
import { formatWon } from "./helpers";

interface WatchlistPanelProps {
  watchlist: PriceWatchItem[];
}

export default function WatchlistPanel({ watchlist }: WatchlistPanelProps) {
  return (
    <article className="rounded-[14px] bg-white px-4 py-4 md:px-5">
      <h3 className="text-[16px] font-semibold text-[#1f2839]">가격 워치리스트</h3>
      <p className="mt-1 text-[11px] text-[#738095]">
        결제 전 목표 가격 도달 알림을 보내는 기능(추가 제안 기능)
      </p>

      <hr className="mt-3 border-0 border-t border-[#edf1f6]" />

      <div className="mt-3 space-y-2">
        {watchlist.map((item, index) => (
          <div key={item.id}>
            <div className="rounded-[10px] bg-[#f7f9fc] p-3">
              <p className="text-[13px] font-semibold text-[#222c3d]">
                {item.productName}
              </p>
              <div className="mt-1 flex items-center justify-between text-[11px] text-[#6f7a8e]">
                <span>현재 {formatWon(item.currentPrice)}</span>
                <span>목표 {formatWon(item.targetPrice)}</span>
              </div>
              <p className="mt-1 text-[11px] text-[#3554b8]">{item.note}</p>
            </div>

            {index < watchlist.length - 1 ? (
              <hr className="mt-2 border-0 border-t border-[#edf1f6]" />
            ) : null}
          </div>
        ))}
      </div>
    </article>
  );
}
