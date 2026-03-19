import {
  PERIOD_TABS,
  formatShortDate,
  formatSignedPercent,
  formatWon,
  getDDay,
  getSavingOpportunity,
  insightLabel,
  insightTone,
  subscriptionLabel,
  subscriptionTone,
  trendTone,
} from "@/app/components/main/helpers";
import type { MarketPulseItem, SpendingItem } from "@/app/types/finance";

const spendingItem: SpendingItem = {
  id: "spending-1",
  date: "2026-03-19",
  merchant: "테스트 상점",
  category: "쇼핑",
  paidAmount: 18000,
  averagePrice: 13500,
  paymentMethod: "테스트 카드",
  linkedAssetId: "asset-1",
  isRecurring: false,
};

const pulseItem = (trend: MarketPulseItem["trend"]): MarketPulseItem => ({
  id: "pulse-1",
  label: "테스트",
  value: "10,000원",
  delta: 0,
  trend,
  hint: "힌트",
});

describe("main helpers", () => {
  it("keeps the expected period tab order", () => {
    expect(PERIOD_TABS).toEqual(["실시간", "1주", "1개월"]);
  });

  it("formats numbers as rounded won strings", () => {
    expect(formatWon(12345.6)).toBe("12,346원");
  });

  it("formats signed percentages", () => {
    expect(formatSignedPercent(12.34)).toBe("+12.3%");
    expect(formatSignedPercent(-7.86)).toBe("-7.9%");
    expect(formatSignedPercent(0)).toBe("0%");
  });

  it("calculates saving opportunity without going below zero", () => {
    expect(getSavingOpportunity(spendingItem)).toBe(4500);
    expect(
      getSavingOpportunity({
        ...spendingItem,
        paidAmount: 12000,
      }),
    ).toBe(0);
  });

  it("formats short dates for the spending list", () => {
    expect(formatShortDate("2026-03-19")).toBe("03.19");
  });
});

describe("getDDay", () => {
  beforeEach(() => {
    jest.useFakeTimers();
    jest.setSystemTime(new Date(2026, 2, 19, 9, 0, 0));
  });

  it("returns a countdown label for future dates", () => {
    expect(getDDay("2026-03-22")).toBe("D-3");
  });

  it("returns today for the current date", () => {
    expect(getDDay("2026-03-19")).toBe("오늘");
  });

  it("returns an elapsed label for past dates", () => {
    expect(getDDay("2026-03-17")).toBe("D+2");
  });
});

describe("tone and label helpers", () => {
  it("maps market pulse trends to color tokens", () => {
    expect(trendTone(pulseItem("up"))).toBe("text-[#d45a4d]");
    expect(trendTone(pulseItem("down"))).toBe("text-[#3059d9]");
    expect(trendTone(pulseItem("flat"))).toBe("text-[#6f788a]");
  });

  it("maps insight severity to tone and label", () => {
    expect(insightTone("high")).toBe("bg-[#fbeeed] text-[#bc4b43]");
    expect(insightTone("medium")).toBe("bg-[#edf2ff] text-[#3657c8]");
    expect(insightTone("low")).toBe("bg-[#f2f4f8] text-[#5f6b80]");
    expect(insightLabel("high")).toBe("높음");
    expect(insightLabel("medium")).toBe("중간");
    expect(insightLabel("low")).toBe("낮음");
  });

  it("maps subscription status to tone and label", () => {
    expect(subscriptionTone("unused")).toBe("bg-[#fbeeed] text-[#bc4b43]");
    expect(subscriptionTone("price_up")).toBe("bg-[#fff4e8] text-[#a76a2d]");
    expect(subscriptionTone("trial")).toBe("bg-[#edf2ff] text-[#3657c8]");
    expect(subscriptionTone("active")).toBe("bg-[#edf6f2] text-[#2c7a57]");
    expect(subscriptionLabel("unused")).toBe("미사용");
    expect(subscriptionLabel("price_up")).toBe("가격상승");
    expect(subscriptionLabel("trial")).toBe("체험중");
    expect(subscriptionLabel("active")).toBe("이용중");
  });
});
