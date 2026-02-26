import type {
  CancellationAlert,
  DashboardData,
  LinkedAsset,
  MarketPulseItem,
  PatternInsight,
  PriceWatchItem,
  SavingChallenge,
  SpendingItem,
  SubscriptionItem,
} from "../types/finance";

const KRW_FORMATTER = new Intl.NumberFormat("ko-KR");

const linkedAssetsSeed: LinkedAsset[] = [
  {
    id: "card-shinhan-mrlife",
    type: "card",
    name: "Mr.Life",
    provider: "신한카드",
    maskedNumber: "****-****-1204",
    billingDay: 10,
  },
  {
    id: "card-samsung-taptap",
    type: "card",
    name: "taptap O",
    provider: "삼성카드",
    maskedNumber: "****-****-4457",
    billingDay: 14,
  },
  {
    id: "card-kb-wise",
    type: "card",
    name: "WISE",
    provider: "KB국민카드",
    maskedNumber: "****-****-9002",
    billingDay: 25,
  },
  {
    id: "acct-kakao-main",
    type: "account",
    name: "생활비 통장",
    provider: "카카오뱅크",
    maskedNumber: "3333-**-4590211",
  },
];

const spendingsSeed: SpendingItem[] = [
  {
    id: "sp-001",
    date: "2026-02-02",
    merchant: "쿠팡로켓프레시",
    category: "생활",
    paidAmount: 48900,
    averagePrice: 41200,
    paymentMethod: "신한 Mr.Life",
    linkedAssetId: "card-shinhan-mrlife",
    isRecurring: false,
    note: "동일 구성 장바구니 기준 평균가",
  },
  {
    id: "sp-002",
    date: "2026-02-03",
    merchant: "스타벅스 문정역점",
    category: "식비",
    paidAmount: 13400,
    averagePrice: 9800,
    paymentMethod: "삼성 taptap O",
    linkedAssetId: "card-samsung-taptap",
    isRecurring: false,
    note: "앱 쿠폰 적용 평균가",
  },
  {
    id: "sp-003",
    date: "2026-02-04",
    merchant: "네이버페이 택시",
    category: "교통",
    paidAmount: 19800,
    averagePrice: 16200,
    paymentMethod: "KB WISE",
    linkedAssetId: "card-kb-wise",
    isRecurring: false,
    note: "시간대 혼잡 요금 반영",
  },
  {
    id: "sp-004",
    date: "2026-02-05",
    merchant: "넷플릭스",
    category: "구독",
    paidAmount: 17000,
    averagePrice: 17000,
    paymentMethod: "신한 Mr.Life",
    linkedAssetId: "card-shinhan-mrlife",
    isRecurring: true,
    note: "표준 요금제",
  },
  {
    id: "sp-005",
    date: "2026-02-06",
    merchant: "배달의민족",
    category: "식비",
    paidAmount: 42900,
    averagePrice: 31000,
    paymentMethod: "KB WISE",
    linkedAssetId: "card-kb-wise",
    isRecurring: false,
    note: "같은 메뉴 오프라인 평균가",
  },
  {
    id: "sp-006",
    date: "2026-02-08",
    merchant: "쿠팡 생필품",
    category: "생활",
    paidAmount: 23900,
    averagePrice: 18000,
    paymentMethod: "신한 Mr.Life",
    linkedAssetId: "card-shinhan-mrlife",
    isRecurring: false,
    note: "최저가 채널 비교",
  },
  {
    id: "sp-007",
    date: "2026-02-10",
    merchant: "무신사",
    category: "쇼핑",
    paidAmount: 129000,
    averagePrice: 99800,
    paymentMethod: "삼성 taptap O",
    linkedAssetId: "card-samsung-taptap",
    isRecurring: false,
    note: "동일 브랜드 30일 평균가",
  },
  {
    id: "sp-008",
    date: "2026-02-12",
    merchant: "올리브영",
    category: "생활",
    paidAmount: 38200,
    averagePrice: 31500,
    paymentMethod: "KB WISE",
    linkedAssetId: "card-kb-wise",
    isRecurring: false,
    note: "멤버십 할인 반영 평균가",
  },
  {
    id: "sp-009",
    date: "2026-02-14",
    merchant: "유튜브 프리미엄",
    category: "구독",
    paidAmount: 14900,
    averagePrice: 14900,
    paymentMethod: "신한 Mr.Life",
    linkedAssetId: "card-shinhan-mrlife",
    isRecurring: true,
    note: "정상 요금",
  },
  {
    id: "sp-010",
    date: "2026-02-15",
    merchant: "GS25 편의점",
    category: "식비",
    paidAmount: 11800,
    averagePrice: 8600,
    paymentMethod: "삼성 taptap O",
    linkedAssetId: "card-samsung-taptap",
    isRecurring: false,
    note: "앱 행사/제휴 할인 평균가",
  },
  {
    id: "sp-011",
    date: "2026-02-16",
    merchant: "이마트 트레이더스",
    category: "생활",
    paidAmount: 156000,
    averagePrice: 162000,
    paymentMethod: "KB WISE",
    linkedAssetId: "card-kb-wise",
    isRecurring: false,
    note: "대용량 구매로 평균보다 저렴",
  },
  {
    id: "sp-012",
    date: "2026-02-17",
    merchant: "메가박스 잠실",
    category: "여가",
    paidAmount: 32000,
    averagePrice: 34000,
    paymentMethod: "삼성 taptap O",
    linkedAssetId: "card-samsung-taptap",
    isRecurring: false,
    note: "제휴 할인 적용",
  },
  {
    id: "sp-013",
    date: "2026-02-18",
    merchant: "쿠팡이츠",
    category: "식비",
    paidAmount: 27500,
    averagePrice: 20000,
    paymentMethod: "KB WISE",
    linkedAssetId: "card-kb-wise",
    isRecurring: false,
    note: "배달비 포함 평균가",
  },
  {
    id: "sp-014",
    date: "2026-02-20",
    merchant: "ChatGPT Plus",
    category: "구독",
    paidAmount: 29000,
    averagePrice: 20000,
    paymentMethod: "신한 Mr.Life",
    linkedAssetId: "card-shinhan-mrlife",
    isRecurring: true,
    note: "팀 플랜/연간결제 환산 평균가",
  },
  {
    id: "sp-015",
    date: "2026-02-21",
    merchant: "네이버쇼핑",
    category: "쇼핑",
    paidAmount: 87000,
    averagePrice: 74200,
    paymentMethod: "KB WISE",
    linkedAssetId: "card-kb-wise",
    isRecurring: false,
    note: "유사 모델 최저가 평균",
  },
  {
    id: "sp-016",
    date: "2026-02-22",
    merchant: "클래스101",
    category: "생산성",
    paidAmount: 18900,
    averagePrice: 12900,
    paymentMethod: "삼성 taptap O",
    linkedAssetId: "card-samsung-taptap",
    isRecurring: true,
    note: "첫 달 할인 후 정상가",
  },
];

const subscriptionsSeed: SubscriptionItem[] = [
  {
    id: "sub-001",
    name: "넷플릭스",
    monthlyFee: 17000,
    billingDay: 5,
    status: "active",
    linkedAssetId: "card-shinhan-mrlife",
    lastUsedAt: "2026-02-20",
    recommendation: "가족 요금제로 전환 시 월 4,250원 절감 가능",
  },
  {
    id: "sub-002",
    name: "유튜브 프리미엄",
    monthlyFee: 14900,
    billingDay: 14,
    status: "active",
    linkedAssetId: "card-shinhan-mrlife",
    lastUsedAt: "2026-02-22",
    recommendation: "6개월 선불 프로모션 확인",
  },
  {
    id: "sub-003",
    name: "쿠팡와우",
    monthlyFee: 7890,
    billingDay: 12,
    status: "active",
    linkedAssetId: "card-kb-wise",
    lastUsedAt: "2026-02-18",
    recommendation: "멤버십 혜택 사용률 82%",
  },
  {
    id: "sub-004",
    name: "Wavve",
    monthlyFee: 10900,
    billingDay: 25,
    status: "unused",
    linkedAssetId: "card-samsung-taptap",
    lastUsedAt: "2025-11-22",
    recommendation: "최근 90일 미사용, 해지 추천",
  },
  {
    id: "sub-005",
    name: "ChatGPT Plus",
    monthlyFee: 29000,
    billingDay: 20,
    status: "price_up",
    linkedAssetId: "card-shinhan-mrlife",
    lastUsedAt: "2026-02-21",
    recommendation: "연간 결제/팀 요금제 비교 필요",
  },
  {
    id: "sub-006",
    name: "클래스101",
    monthlyFee: 18900,
    billingDay: 28,
    status: "trial",
    linkedAssetId: "card-samsung-taptap",
    lastUsedAt: "2026-02-12",
    recommendation: "체험 종료 전 이용빈도 점검 필요",
  },
];

const patternInsightsSeed: PatternInsight[] = [
  {
    id: "insight-001",
    title: "주말 야간 배달 집중",
    detail: "21시 이후 식비 결제가 집중되어 배달비 비중이 평균보다 2.1배 높습니다.",
    level: "high",
    expectedSaving: 38000,
  },
  {
    id: "insight-002",
    title: "쇼핑 카테고리 단가 과다",
    detail: "쇼핑 결제 2건이 평균가 대비 17.8% 높게 결제되었습니다.",
    level: "high",
    expectedSaving: 24000,
  },
  {
    id: "insight-003",
    title: "월 중반 이후 지출 가속",
    detail: "15일 이후 결제액이 초반 대비 44% 증가했습니다.",
    level: "medium",
    expectedSaving: 18000,
  },
  {
    id: "insight-004",
    title: "생활/교통 지출은 안정적",
    detail: "교통비와 대형마트 결제는 평균가 범위 내에서 유지되고 있습니다.",
    level: "low",
    expectedSaving: 0,
  },
];

const alertsSeed: CancellationAlert[] = [
  {
    id: "alert-001",
    type: "unused",
    title: "Wavve 해지 추천",
    message: "최근 90일 미사용입니다. 자동결제 전 해지 시 월 10,900원 절약됩니다.",
    dueDate: "2026-02-25",
    actionLabel: "해지 예약",
    relatedSubscriptionId: "sub-004",
  },
  {
    id: "alert-002",
    type: "trial_end",
    title: "클래스101 체험 종료 임박",
    message: "2월 28일 체험 종료 후 자동 결제가 시작됩니다.",
    dueDate: "2026-02-28",
    actionLabel: "결제 차단",
    relatedSubscriptionId: "sub-006",
  },
  {
    id: "alert-003",
    type: "price_up",
    title: "ChatGPT Plus 요금 점검",
    message: "환율 영향으로 체감 비용 상승. 연간/팀 요금제로 전환 시 비용 절감 가능.",
    dueDate: "2026-03-20",
    actionLabel: "요금제 비교",
    relatedSubscriptionId: "sub-005",
  },
];

const challengesSeed: SavingChallenge[] = [
  {
    id: "challenge-001",
    title: "배달 4회 중 1회 픽업 전환",
    action: "이번 주 배달 주문 1건을 픽업으로 바꾸면 수수료를 줄일 수 있습니다.",
    expectedSaving: 25000,
    confidence: "high",
  },
  {
    id: "challenge-002",
    title: "미사용 구독 정리",
    action: "Wavve/클래스101 사용 여부를 확인하고 필요 없으면 해지하세요.",
    expectedSaving: 29800,
    confidence: "high",
  },
  {
    id: "challenge-003",
    title: "쇼핑 결제 전 가격 비교 알림",
    action: "3만원 이상 쇼핑 결제 전 평균가 알림을 켜면 충동 결제를 줄일 수 있습니다.",
    expectedSaving: 18000,
    confidence: "medium",
  },
];

const watchlistSeed: PriceWatchItem[] = [
  {
    id: "watch-001",
    productName: "에어팟 프로 2 USB-C",
    currentPrice: 329000,
    targetPrice: 299000,
    averageMarketPrice: 310000,
    note: "가격 하락 알림을 켜면 예상 절감 30,000원",
  },
  {
    id: "watch-002",
    productName: "닌텐도 스위치 OLED",
    currentPrice: 385000,
    targetPrice: 339000,
    averageMarketPrice: 358000,
    note: "카드 청구할인 시즌에 구매 추천",
  },
  {
    id: "watch-003",
    productName: "다이슨 V12",
    currentPrice: 789000,
    targetPrice: 699000,
    averageMarketPrice: 735000,
    note: "직구/오픈마켓 평균가 기준",
  },
];

function cloneData<T>(value: T): T {
  return JSON.parse(JSON.stringify(value)) as T;
}

function delay(ms: number): Promise<void> {
  return new Promise((resolve) => {
    setTimeout(resolve, ms);
  });
}

function formatWon(amount: number): string {
  return `${KRW_FORMATTER.format(Math.round(amount))}원`;
}

function buildMarketPulse(params: {
  totalSpent: number;
  previousMonthSpent: number;
  potentialSavings: number;
  unusedSubscriptionCost: number;
  nextMonthForecast: number;
  linkedAssetCount: number;
}): MarketPulseItem[] {
  const spendDeltaPercent =
    ((params.totalSpent - params.previousMonthSpent) / params.previousMonthSpent) * 100;
  const baselineSavings = 90500;
  const savingsDeltaPercent =
    ((params.potentialSavings - baselineSavings) / baselineSavings) * 100;
  const leakDeltaPercent = -7.2;
  const forecastDeltaPercent = -6.8;

  return [
    {
      id: "pulse-spent",
      label: "이번 달 결제액",
      value: formatWon(params.totalSpent),
      delta: Number(spendDeltaPercent.toFixed(1)),
      trend: spendDeltaPercent >= 0 ? "up" : "down",
      hint: "전월 대비 결제 변화",
    },
    {
      id: "pulse-saving",
      label: "절약 가능 금액",
      value: formatWon(params.potentialSavings),
      delta: Number(savingsDeltaPercent.toFixed(1)),
      trend: savingsDeltaPercent >= 0 ? "up" : "down",
      hint: "GPT 평균가 비교 기준",
    },
    {
      id: "pulse-subscription",
      label: "구독 누수",
      value: formatWon(params.unusedSubscriptionCost),
      delta: leakDeltaPercent,
      trend: "down",
      hint: "미사용/체험 종료 예정",
    },
    {
      id: "pulse-forecast",
      label: "다음 달 예상 지출",
      value: formatWon(params.nextMonthForecast),
      delta: forecastDeltaPercent,
      trend: "down",
      hint: "절약 루틴 적용 가정",
    },
    {
      id: "pulse-assets",
      label: "연동 자산",
      value: `${params.linkedAssetCount}개`,
      delta: 0,
      trend: "flat",
      hint: "카드/계좌 SSAFY 모의연동",
    },
  ];
}

// 실제 SSAFY API 연동 시 이 함수들만 교체하면 페이지 컴포넌트는 그대로 재사용할 수 있다.
export async function fetchLinkedAssets(): Promise<LinkedAsset[]> {
  await delay(120);
  return cloneData(linkedAssetsSeed);
}

export async function fetchMonthlySpendings(
  monthLabel: string,
): Promise<SpendingItem[]> {
  void monthLabel;
  await delay(190);
  return cloneData(spendingsSeed);
}

export async function fetchSubscriptions(): Promise<SubscriptionItem[]> {
  await delay(170);
  return cloneData(subscriptionsSeed);
}

export async function fetchPatternInsights(): Promise<PatternInsight[]> {
  await delay(140);
  return cloneData(patternInsightsSeed);
}

export async function fetchCancellationAlerts(): Promise<CancellationAlert[]> {
  await delay(160);
  return cloneData(alertsSeed);
}

export async function fetchSavingChallenges(): Promise<SavingChallenge[]> {
  await delay(130);
  return cloneData(challengesSeed);
}

export async function fetchPriceWatchlist(): Promise<PriceWatchItem[]> {
  await delay(115);
  return cloneData(watchlistSeed);
}

export async function fetchMainPageData(
  monthLabel = "2026년 2월",
): Promise<DashboardData> {
  const [
    linkedAssets,
    spendings,
    subscriptions,
    patternInsights,
    alerts,
    challenges,
    watchlist,
  ] = await Promise.all([
    fetchLinkedAssets(),
    fetchMonthlySpendings(monthLabel),
    fetchSubscriptions(),
    fetchPatternInsights(),
    fetchCancellationAlerts(),
    fetchSavingChallenges(),
    fetchPriceWatchlist(),
  ]);

  const totalSpent = spendings.reduce((sum, spending) => sum + spending.paidAmount, 0);
  const potentialSavings = spendings.reduce((sum, spending) => {
    const opportunity = Math.max(0, spending.paidAmount - spending.averagePrice);
    return sum + opportunity;
  }, 0);
  const previousMonthSpent = 674000;

  const subscriptionCost = subscriptions.reduce((sum, subscription) => {
    if (subscription.status === "trial") {
      return sum;
    }
    return sum + subscription.monthlyFee;
  }, 0);

  const unusedSubscriptionCost = subscriptions.reduce((sum, subscription) => {
    if (subscription.status === "unused" || subscription.status === "trial") {
      return sum + subscription.monthlyFee;
    }
    return sum;
  }, 0);

  const nextMonthForecast = Math.round(
    totalSpent * 1.04 - potentialSavings * 0.5 - unusedSubscriptionCost,
  );

  const summary = {
    monthLabel,
    totalSpent,
    potentialSavings,
    previousMonthSpent,
    subscriptionCost,
    unusedSubscriptionCost,
    nextMonthForecast,
    dailySpendTrend: [
      18000, 26000, 19000, 42000, 53000, 29000, 27000, 39000, 22000, 46000, 81000,
      44000, 23000, 58000, 33000, 112000, 28000, 75000, 47000, 96000,
    ],
  };

  const marketPulse = buildMarketPulse({
    totalSpent,
    previousMonthSpent,
    potentialSavings,
    unusedSubscriptionCost,
    nextMonthForecast,
    linkedAssetCount: linkedAssets.length,
  });

  return {
    generatedAt: new Date().toISOString(),
    marketPulse,
    summary,
    linkedAssets,
    spendings,
    patternInsights,
    subscriptions,
    alerts,
    challenges,
    watchlist,
  };
}
