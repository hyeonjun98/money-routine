import type { CancellationAlert } from "@/app/types/finance";
import { getDDay } from "./helpers";

interface PatternAlertPanelProps {
  alerts: CancellationAlert[];
}

export default function PatternAlertPanel({
  alerts,
}: PatternAlertPanelProps) {
  return (
    <article className="rounded-[14px] bg-white px-4 py-4 md:px-5">
      <h3 className="text-[16px] font-semibold text-[#1f2839]">소비 패턴 알림</h3>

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
    </article>
  );
}
