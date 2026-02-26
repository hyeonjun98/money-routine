export type SpendCategory =
  | "식비"
  | "생활"
  | "교통"
  | "쇼핑"
  | "구독"
  | "여가"
  | "건강"
  | "생산성";

export interface SpendingItem {
  id: string;
  date: string;
  merchant: string;
  category: SpendCategory;
  paidAmount: number;
  averagePrice: number;
  paymentMethod: string;
  linkedAssetId: string;
  isRecurring: boolean;
  note?: string;
}

export interface MarketPulseItem {
  id: string;
  label: string;
  value: string;
  delta: number;
  trend: "up" | "down" | "flat";
  hint: string;
}

export interface MonthlySummary {
  monthLabel: string;
  totalSpent: number;
  potentialSavings: number;
  previousMonthSpent: number;
  subscriptionCost: number;
  unusedSubscriptionCost: number;
  nextMonthForecast: number;
  dailySpendTrend: number[];
}

export interface PatternInsight {
  id: string;
  title: string;
  detail: string;
  level: "high" | "medium" | "low";
  expectedSaving: number;
}

export interface LinkedAsset {
  id: string;
  type: "card" | "account";
  name: string;
  provider: string;
  maskedNumber: string;
  billingDay?: number;
}

export interface SubscriptionItem {
  id: string;
  name: string;
  monthlyFee: number;
  billingDay: number;
  status: "active" | "unused" | "trial" | "price_up";
  linkedAssetId: string;
  lastUsedAt: string;
  recommendation: string;
}

export interface CancellationAlert {
  id: string;
  type: "renewal" | "unused" | "price_up" | "trial_end";
  title: string;
  message: string;
  dueDate: string;
  actionLabel: string;
  relatedSubscriptionId?: string;
}

export interface SavingChallenge {
  id: string;
  title: string;
  action: string;
  expectedSaving: number;
  confidence: "high" | "medium";
}

export interface PriceWatchItem {
  id: string;
  productName: string;
  currentPrice: number;
  targetPrice: number;
  averageMarketPrice: number;
  note: string;
}

export interface DashboardData {
  generatedAt: string;
  marketPulse: MarketPulseItem[];
  summary: MonthlySummary;
  linkedAssets: LinkedAsset[];
  spendings: SpendingItem[];
  patternInsights: PatternInsight[];
  subscriptions: SubscriptionItem[];
  alerts: CancellationAlert[];
  challenges: SavingChallenge[];
  watchlist: PriceWatchItem[];
}
