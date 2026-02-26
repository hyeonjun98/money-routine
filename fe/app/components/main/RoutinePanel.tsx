import type { CancellationAlert, SavingChallenge } from "@/app/types/finance";
import { formatWon, getDDay } from "./helpers";

interface RoutinePanelProps {
  alerts: CancellationAlert[];
  challenges: SavingChallenge[];
}

export default function RoutinePanel({
  alerts,
  challenges,
}: RoutinePanelProps) {
  return (
    <article className="rounded-[14px] bg-white px-4 py-4 md:px-5">
      <h3 className="text-[16px] font-semibold text-[#1f2839]">알림 & 절약 루틴</h3>

      <hr className="mt-3 border-0 border-t border-[#edf1f6]" />

      <div className="mt-3 space-y-2">
        {alerts.map((alert, index) => (
          <div key={alert.id}>
            <div className="rounded-[10px] bg-[#f7f9fc] p-3">
              <div className="flex items-start justify-between gap-3">
                <div>
                  <p className="text-[13px] font-semibold text-[#222c3d]">{alert.title}</p>
                  <p className="mt-1 text-[11px] leading-5 text-[#707b90]">
                    {alert.message}
                  </p>
                </div>
                <span className="rounded-full bg-[#f3f6fb] px-2 py-0.5 text-[10px] font-semibold text-[#637086]">
                  {getDDay(alert.dueDate)}
                </span>
              </div>

              <button
                className="mt-2 rounded-[8px] bg-[#eaf0ff] px-3 py-1.5 text-[11px] font-semibold text-[#334fbe]"
                type="button"
              >
                {alert.actionLabel}
              </button>
            </div>

            {index < alerts.length - 1 ? (
              <hr className="mt-2 border-0 border-t border-[#edf1f6]" />
            ) : null}
          </div>
        ))}
      </div>

      <hr className="mt-3 border-0 border-t border-[#edf1f6]" />

      <div className="mt-3 rounded-[10px] bg-[#f8faff] p-3">
        <p className="text-[13px] font-semibold text-[#1f2839]">자동 절약 챌린지</p>

        <ul className="mt-2 space-y-2">
          {challenges.map((challenge) => (
            <li
              className="rounded-[10px] bg-white px-3 py-2 text-[11px] text-[#677287]"
              key={challenge.id}
            >
              <p className="font-semibold text-[#202a3c]">{challenge.title}</p>
              <p className="mt-0.5">{challenge.action}</p>
              <p className="mt-1 font-semibold text-[#3554b8]">
                예상 절약 {formatWon(challenge.expectedSaving)}
              </p>
            </li>
          ))}
        </ul>
      </div>
    </article>
  );
}
