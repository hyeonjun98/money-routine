import {
  fetchLinkedAssets,
  fetchMainPageData,
  fetchMonthlySpendings,
} from "@/app/lib/mockApi";

async function resolveAfterTimers<T>(promise: Promise<T>): Promise<T> {
  await jest.runAllTimersAsync();
  return promise;
}

describe("mockApi", () => {
  beforeEach(() => {
    jest.useFakeTimers();
    jest.setSystemTime(new Date(2026, 2, 19, 9, 0, 0));
  });

  it("aggregates dashboard summary values from the seeded data", async () => {
    const data = await resolveAfterTimers(fetchMainPageData("2026년 4월"));
    const totalSpent = data.spendings.reduce(
      (sum, spending) => sum + spending.paidAmount,
      0,
    );
    const potentialSavings = data.spendings.reduce((sum, spending) => {
      return sum + Math.max(0, spending.paidAmount - spending.averagePrice);
    }, 0);
    const subscriptionCost = data.subscriptions.reduce((sum, subscription) => {
      if (subscription.status === "trial") {
        return sum;
      }
      return sum + subscription.monthlyFee;
    }, 0);
    const unusedSubscriptionCost = data.subscriptions.reduce(
      (sum, subscription) => {
        if (
          subscription.status === "unused" ||
          subscription.status === "trial"
        ) {
          return sum + subscription.monthlyFee;
        }
        return sum;
      },
      0,
    );

    expect(data.summary.monthLabel).toBe("2026년 4월");
    expect(data.summary.totalSpent).toBe(totalSpent);
    expect(data.summary.potentialSavings).toBe(potentialSavings);
    expect(data.summary.subscriptionCost).toBe(subscriptionCost);
    expect(data.summary.unusedSubscriptionCost).toBe(unusedSubscriptionCost);
    expect(data.summary.nextMonthForecast).toBe(
      Math.round(totalSpent * 1.04 - potentialSavings * 0.5 - unusedSubscriptionCost),
    );
    expect(data.marketPulse).toHaveLength(5);
    expect(data.marketPulse.find((item) => item.id === "pulse-assets")?.value).toBe(
      `${data.linkedAssets.length}개`,
    );
    expect(Number.isNaN(Date.parse(data.generatedAt))).toBe(false);
  });

  it("returns cloned data instead of exposing mutable seed references", async () => {
    const firstAssets = await resolveAfterTimers(fetchLinkedAssets());
    firstAssets[0].provider = "변경된 카드사";

    const secondAssets = await resolveAfterTimers(fetchLinkedAssets());
    expect(secondAssets[0].provider).toBe("신한카드");

    const firstSpendings = await resolveAfterTimers(fetchMonthlySpendings("2026년 4월"));
    firstSpendings[0].merchant = "수정된 상점";

    const secondSpendings = await resolveAfterTimers(fetchMonthlySpendings("2026년 4월"));
    expect(secondSpendings[0].merchant).toBe("쿠팡로켓프레시");
  });
});
