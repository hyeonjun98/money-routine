import { formatWon } from "./helpers";

interface MobileSavingBarProps {
  potentialSavings: number;
}

export default function MobileSavingBar({
  potentialSavings,
}: MobileSavingBarProps) {
  return (
    <div className="fixed inset-x-0 bottom-0 z-30 border-t border-[#dfe6f2] bg-white/95 px-3 py-3 backdrop-blur-sm md:hidden">
      <div className="flex items-center justify-between gap-2">
        <div>
          <p className="text-[11px] text-[#728096]">이번 달 절약 가능</p>
          <p className="text-[17px] font-semibold text-[#3159d6]">
            {formatWon(potentialSavings)}
          </p>
        </div>

        <button
          className="rounded-[8px] border border-[var(--brand)] bg-[var(--brand)] px-3 py-1.5 text-[12px] font-semibold text-white"
          type="button"
        >
          절약 루틴 시작
        </button>
      </div>
    </div>
  );
}

