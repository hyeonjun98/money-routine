import type { SubscriptionItem } from "@/app/types/finance";
import {
  formatWon,
  subscriptionLabel,
  subscriptionTone,
} from "./helpers";

interface SubscriptionPanelProps {
  linkedAssetMap: Map<string, string>;
  subscriptions: SubscriptionItem[];
  unusedSubscriptionCost: number;
}

export default function SubscriptionPanel({
  linkedAssetMap,
  subscriptions,
  unusedSubscriptionCost,
}: SubscriptionPanelProps) {
  return (
    <article className="rounded-[14px] bg-white px-4 py-4 md:px-5">
      <div className="flex items-end justify-between gap-2">
        <h3 className="text-[16px] font-semibold text-[#1f2839]">
          구독 관리 및 해지 알림
        </h3>
        <span className="rounded-full bg-[#edf2ff] px-2.5 py-1 text-[11px] font-semibold text-[#3554b8]">
          {formatWon(unusedSubscriptionCost)} 누수
        </span>
      </div>

      <hr className="mt-3 border-0 border-t border-[#edf1f6]" />

      <div className="mt-3 space-y-2">
        {subscriptions.map((subscription, index) => {
          const linkedAsset = linkedAssetMap.get(subscription.linkedAssetId);

          return (
            <div key={subscription.id}>
              <div className="rounded-[10px] bg-[#f7f9fc] p-3">
                <div className="flex items-start justify-between gap-2">
                  <div>
                    <p className="text-[13px] font-semibold text-[#20293a]">
                      {subscription.name}
                    </p>
                    <p className="text-[11px] text-[#778297]">
                      {formatWon(subscription.monthlyFee)} · 매월 {subscription.billingDay}일 · {" "}
                      {linkedAsset}
                    </p>
                  </div>

                  <span
                    className={`rounded-full px-2 py-0.5 text-[10px] font-semibold ${subscriptionTone(subscription.status)}`}
                  >
                    {subscriptionLabel(subscription.status)}
                  </span>
                </div>

                <p className="mt-1.5 text-[11px] text-[#6c778d]">
                  {subscription.recommendation}
                </p>
              </div>

              {index < subscriptions.length - 1 ? (
                <hr className="mt-2 border-0 border-t border-[#edf1f6]" />
              ) : null}
            </div>
          );
        })}
      </div>
    </article>
  );
}
