import type {
  MarketPulseItem,
  PatternInsight,
  SpendCategory,
  SpendingItem,
  SubscriptionItem,
} from "@/app/types/finance";

export type PeriodTab = "실시간" | "1주" | "1개월";
export type CategoryTab = "전체" | SpendCategory;

export const PERIOD_TABS: PeriodTab[] = ["실시간", "1주", "1개월"];

const KRW_FORMATTER = new Intl.NumberFormat("ko-KR");
const SIGNED_FORMATTER = new Intl.NumberFormat("ko-KR", {
  maximumFractionDigits: 1,
});

export function formatWon(value: number): string {
  return `${KRW_FORMATTER.format(Math.round(value))}원`;
}

export function formatSignedPercent(value: number): string {
  const sign = value > 0 ? "+" : value < 0 ? "-" : "";
  return `${sign}${SIGNED_FORMATTER.format(Math.abs(value))}%`;
}

export function getSavingOpportunity(item: SpendingItem): number {
  return Math.max(0, item.paidAmount - item.averagePrice);
}

export function formatShortDate(value: string): string {
  return value.slice(5).replace("-", ".");
}

function parseDateOnly(value: string): Date {
  const [year, month, day] = value.split("-").map(Number);
  return new Date(year, month - 1, day);
}

export function getDDay(targetDate: string): string {
  const now = new Date();
  const today = new Date(now.getFullYear(), now.getMonth(), now.getDate());
  const target = parseDateOnly(targetDate);
  const diff = Math.ceil(
    (target.getTime() - today.getTime()) / (1000 * 60 * 60 * 24),
  );

  if (diff > 0) {
    return `D-${diff}`;
  }

  if (diff === 0) {
    return "오늘";
  }

  return `D+${Math.abs(diff)}`;
}

export function trendTone(item: MarketPulseItem): string {
  if (item.trend === "up") {
    return "text-[#d45a4d]";
  }
  if (item.trend === "down") {
    return "text-[#3059d9]";
  }
  return "text-[#6f788a]";
}

export function insightTone(level: PatternInsight["level"]): string {
  if (level === "high") {
    return "bg-[#fbeeed] text-[#bc4b43]";
  }
  if (level === "medium") {
    return "bg-[#edf2ff] text-[#3657c8]";
  }
  return "bg-[#f2f4f8] text-[#5f6b80]";
}

export function insightLabel(level: PatternInsight["level"]): string {
  if (level === "high") {
    return "높음";
  }
  if (level === "medium") {
    return "중간";
  }
  return "낮음";
}

export function subscriptionTone(status: SubscriptionItem["status"]): string {
  if (status === "unused") {
    return "bg-[#fbeeed] text-[#bc4b43]";
  }
  if (status === "price_up") {
    return "bg-[#fff4e8] text-[#a76a2d]";
  }
  if (status === "trial") {
    return "bg-[#edf2ff] text-[#3657c8]";
  }
  return "bg-[#edf6f2] text-[#2c7a57]";
}

export function subscriptionLabel(status: SubscriptionItem["status"]): string {
  if (status === "unused") {
    return "미사용";
  }
  if (status === "price_up") {
    return "가격상승";
  }
  if (status === "trial") {
    return "체험중";
  }
  return "이용중";
}
