"use client";

import { useEffect, useMemo, useRef, useState } from "react";
import {
  BellRing,
  ChartNoAxesCombined,
  ChevronRight,
  LayoutGrid,
  ListChecks,
  WalletCards,
} from "lucide-react";
import {
  siClaude,
  siNetflix,
  siOpenaigym,
  type SimpleIcon,
} from "simple-icons";
import { fetchMainPageData } from "@/app/lib/mockApi";
import type { DashboardData } from "@/app/types/finance";
import LoadingSkeleton from "./LoadingSkeleton";
import MainFooter from "./MainFooter";
import MainHeader from "./MainHeader";
import MarketPulseSection from "./MarketPulseSection";
import MobileSavingBar from "./MobileSavingBar";
import SelectedSpendingPanel from "./SelectedSpendingPanel";
import SpendingAnalysisSection from "./SpendingAnalysisSection";
import SummaryCards from "./SummaryCards";
import {
  type CategoryTab,
  getSavingOpportunity,
} from "./helpers";

type SidebarItemId =
  | "overview"
  | "insights"
  | "subscriptions"
  | "routine"
  | "watchlist";

interface SidebarItem {
  actionLabel: string;
  description: string;
  id: SidebarItemId;
  label: string;
}

const SIDEBAR_ITEMS: SidebarItem[] = [
  {
    actionLabel: "요약 보기",
    description: "이번 달 카드·구독 흐름을 빠르게 확인합니다.",
    id: "overview",
    label: "개요",
  },
  {
    actionLabel: "리포트 보기",
    description: "AI가 포착한 소비 패턴과 절약 힌트를 확인합니다.",
    id: "insights",
    label: "인사이트",
  },
  {
    actionLabel: "구독 점검",
    description: "누수 가능성이 있는 구독 상품을 우선 정리합니다.",
    id: "subscriptions",
    label: "구독",
  },
  {
    actionLabel: "루틴 확인",
    description: "해지 알림과 자동 절약 챌린지를 체크합니다.",
    id: "routine",
    label: "루틴",
  },
  {
    actionLabel: "목록 보기",
    description: "목표 가격 도달 전후로 워치리스트를 추적합니다.",
    id: "watchlist",
    label: "워치",
  },
];

const SIDEBAR_RAIL_WIDTH = 68;
const SIDEBAR_PANEL_WIDTH = 300;
const HOVER_SELECT_DELAY_MS = 220;

type PersonalizedSubscriptionService = "netflix" | "gpt-pro" | "claude-pro";

interface PersonalizedSubscription {
  cancelAt: string;
  id: string;
  monthlyPrice: number;
  paymentMethod: string;
  planLabel: string;
  registeredAt: string;
  service: PersonalizedSubscriptionService;
  serviceLabel: string;
}

const PERSONALIZED_SUBSCRIPTIONS: PersonalizedSubscription[] = [
  {
    cancelAt: "2026.03.02",
    id: "sub-netflix",
    monthlyPrice: 17000,
    paymentMethod: "신한 Deep Dream",
    planLabel: "프리미엄 4K",
    registeredAt: "2025.11.02",
    service: "netflix",
    serviceLabel: "Netflix",
  },
  {
    cancelAt: "2026.03.11",
    id: "sub-gpt-pro",
    monthlyPrice: 29000,
    paymentMethod: "KB My WE:SH",
    planLabel: "ChatGPT Pro",
    registeredAt: "2025.12.11",
    service: "gpt-pro",
    serviceLabel: "GPT Pro",
  },
  {
    cancelAt: "2026.03.17",
    id: "sub-claude-pro",
    monthlyPrice: 30000,
    paymentMethod: "현대 ZERO",
    planLabel: "Claude Pro",
    registeredAt: "2026.01.17",
    service: "claude-pro",
    serviceLabel: "Claude",
  },
];

const SUBSCRIPTION_SERVICE_ICONS: Record<
  PersonalizedSubscriptionService,
  SimpleIcon
> = {
  "claude-pro": siClaude,
  "gpt-pro": siOpenaigym,
  netflix: siNetflix,
};

function SidebarIcon({ id }: { id: SidebarItemId }) {
  const iconClassName = "h-4 w-4 text-[#3a4660]";

  if (id === "overview") {
    return <LayoutGrid className={iconClassName} strokeWidth={1.8} />;
  }

  if (id === "insights") {
    return <ChartNoAxesCombined className={iconClassName} strokeWidth={1.8} />;
  }

  if (id === "subscriptions") {
    return <WalletCards className={iconClassName} strokeWidth={1.8} />;
  }

  if (id === "routine") {
    return <BellRing className={iconClassName} strokeWidth={1.8} />;
  }

  return <ListChecks className={iconClassName} strokeWidth={1.8} />;
}

function SubscriptionServiceIcon({
  service,
}: {
  service: PersonalizedSubscriptionService;
}) {
  const icon = SUBSCRIPTION_SERVICE_ICONS[service];
  return (
    <span className="inline-flex h-8 w-8 items-center justify-center rounded-lg bg-[#f5f7fb]">
      <svg
        aria-hidden="true"
        className="h-4 w-4"
        style={{ color: `#${icon.hex}` }}
        viewBox="0 0 24 24"
      >
        <path d={icon.path} fill="currentColor" />
      </svg>
      <span className="sr-only">{icon.title}</span>
    </span>
  );
}

export default function MainPage() {
  const [data, setData] = useState<DashboardData | null>(null);
  const [loading, setLoading] = useState(true);
  const [category, setCategory] = useState<CategoryTab>("전체");
  const [selectedSpendingId, setSelectedSpendingId] = useState<string | null>(
    null,
  );
  const [sidebarExpanded, setSidebarExpanded] = useState(false);
  const [activeSidebarItemId, setActiveSidebarItemId] =
    useState<SidebarItemId>("overview");
  const hoverSelectTimerRef = useRef<ReturnType<typeof setTimeout> | null>(
    null,
  );

  useEffect(() => {
    let active = true;

    fetchMainPageData("2026년 2월")
      .then((result) => {
        if (!active) {
          return;
        }

        setData(result);
      })
      .finally(() => {
        if (!active) {
          return;
        }

        setLoading(false);
      });

    return () => {
      active = false;
    };
  }, []);

  useEffect(() => {
    return () => {
      if (hoverSelectTimerRef.current) {
        clearTimeout(hoverSelectTimerRef.current);
      }
    };
  }, []);

  const categoryTabs = useMemo<CategoryTab[]>(() => {
    if (!data) {
      return ["전체"];
    }

    return [
      "전체",
      ...Array.from(new Set(data.spendings.map((item) => item.category))),
    ];
  }, [data]);

  const filteredSpendings = useMemo(() => {
    if (!data) {
      return [];
    }

    const spendings =
      category === "전체"
        ? data.spendings
        : data.spendings.filter((item) => item.category === category);

    return [...spendings].sort(
      (left, right) => getSavingOpportunity(right) - getSavingOpportunity(left),
    );
  }, [category, data]);

  const filteredSavingTotal = useMemo(() => {
    return filteredSpendings.reduce(
      (sum, item) => sum + getSavingOpportunity(item),
      0,
    );
  }, [filteredSpendings]);

  const selectedSpending = useMemo(() => {
    if (filteredSpendings.length === 0) {
      return null;
    }

    if (!selectedSpendingId) {
      return filteredSpendings[0];
    }

    return (
      filteredSpendings.find((item) => item.id === selectedSpendingId) ??
      filteredSpendings[0]
    );
  }, [filteredSpendings, selectedSpendingId]);

  const activeSelectedSpendingId = selectedSpending?.id ?? null;

  const clearHoverSelectTimer = () => {
    if (hoverSelectTimerRef.current) {
      clearTimeout(hoverSelectTimerRef.current);
      hoverSelectTimerRef.current = null;
    }
  };

  const handleSpendingHoverStart = (spendingId: string) => {
    if (activeSelectedSpendingId === spendingId) {
      return;
    }

    clearHoverSelectTimer();
    hoverSelectTimerRef.current = setTimeout(() => {
      setSelectedSpendingId(spendingId);
      hoverSelectTimerRef.current = null;
    }, HOVER_SELECT_DELAY_MS);
  };

  const handleSpendingHoverEnd = () => {
    clearHoverSelectTimer();
  };

  const handleSpendingSelect = (spendingId: string) => {
    clearHoverSelectTimer();
    setSelectedSpendingId(spendingId);
  };

  const challengeExpectedSaving = useMemo(() => {
    if (!data) {
      return 0;
    }

    return data.challenges.reduce(
      (sum, challenge) => sum + challenge.expectedSaving,
      0,
    );
  }, [data]);

  const generatedAtLabel = useMemo(() => {
    if (!data) {
      return "";
    }

    return new Date(data.generatedAt).toLocaleString("ko-KR", {
      month: "2-digit",
      day: "2-digit",
      hour: "2-digit",
      minute: "2-digit",
    });
  }, [data]);

  const linkedAssetMap = useMemo(() => {
    if (!data) {
      return new Map<string, string>();
    }

    return new Map(
      data.linkedAssets.map((asset) => [
        asset.id,
        `${asset.provider} ${asset.name}`,
      ]),
    );
  }, [data]);

  const selectedLinkedAssetLabel = useMemo(() => {
    if (!selectedSpending) {
      return undefined;
    }

    return linkedAssetMap.get(selectedSpending.linkedAssetId);
  }, [linkedAssetMap, selectedSpending]);

  const activeSidebarItem = useMemo(() => {
    return (
      SIDEBAR_ITEMS.find((item) => item.id === activeSidebarItemId) ??
      SIDEBAR_ITEMS[0]
    );
  }, [activeSidebarItemId]);

  const personalizedSubscriptionTotalLabel = useMemo(() => {
    const total = PERSONALIZED_SUBSCRIPTIONS.reduce(
      (sum, subscription) => sum + subscription.monthlyPrice,
      0,
    );

    return `₩${new Intl.NumberFormat("ko-KR").format(total)}/월`;
  }, []);

  return (
    <div className="flex min-h-screen bg-white">
      <div className="flex min-w-0 flex-1 flex-col">
        <MainHeader activeNav="home" />

        <main className="min-w-0 flex-1 px-3 pb-24 pt-3 md:px-6 md:pb-10 md:pt-4 xl:px-7">
          <div className="mx-auto max-w-7xl">
            {loading || !data ? (
              <LoadingSkeleton />
            ) : (
              <>
                <MarketPulseSection
                  generatedAtLabel={generatedAtLabel}
                  marketPulse={data.marketPulse}
                  monthLabel={data.summary.monthLabel}
                />
                {/* <hr className="my-3 border-0 border-t border-[#e1e7f1]" />

                <SummaryCards
                  challengeExpectedSaving={challengeExpectedSaving}
                  potentialSavings={data.summary.potentialSavings}
                  subscriptionCost={data.summary.subscriptionCost}
                  totalSpent={data.summary.totalSpent}
                /> */}
                <hr className="my-3 border-0 border-t border-[#e1e7f1]" />

                <section className="grid gap-3 xl:grid-cols-[minmax(0,1.8fr)_minmax(340px,0.95fr)]">
                  <SpendingAnalysisSection
                    category={category}
                    categoryTabs={categoryTabs}
                    filteredSavingTotal={filteredSavingTotal}
                    filteredSpendings={filteredSpendings}
                    onSpendingHoverEnd={handleSpendingHoverEnd}
                    onSpendingHoverStart={handleSpendingHoverStart}
                    onSpendingSelect={handleSpendingSelect}
                    onCategoryChange={setCategory}
                    selectedSpendingId={activeSelectedSpendingId}
                  />

                  <aside className="grid content-start gap-0 xl:sticky xl:top-4 xl:self-start">
                    <div className="soft-scroll xl:max-h-[calc(100vh-1rem)] xl:overflow-y-auto xl:pr-1">
                      <SelectedSpendingPanel
                        allSpendings={data.spendings}
                        linkedAssetLabel={selectedLinkedAssetLabel}
                        spending={selectedSpending}
                      />
                    </div>
                  </aside>
                </section>
              </>
            )}
          </div>
        </main>

        <MainFooter />
      </div>

      <aside
        className="relative hidden h-screen shrink-0 overflow-hidden border-l border-[var(--line)] bg-white shadow-[-10px_0_24px_rgba(15,23,42,0.04)] transition-[width] duration-300 ease-out md:sticky md:top-0 md:block"
        style={{
          width: sidebarExpanded
            ? SIDEBAR_RAIL_WIDTH + SIDEBAR_PANEL_WIDTH
            : SIDEBAR_RAIL_WIDTH,
        }}
      >
        <div
          className="absolute inset-y-0 z-0 border-r border-[#e5ebf4] bg-white"
          style={{
            right: SIDEBAR_RAIL_WIDTH,
            width: SIDEBAR_PANEL_WIDTH,
          }}
        >
          <div className="flex h-full flex-col">
            <div className="px-3 pb-2 pt-3">
              <p className="text-[13px] font-semibold text-[#1f2839]">
                {activeSidebarItem.label}
              </p>
              <p className="mt-1 text-[11px] leading-5 text-[#667389]">
                {activeSidebarItem.description}
              </p>
            </div>

            <hr className="mx-3 mb-3 border-0 border-t border-[#e5ebf4]" />

            {activeSidebarItemId === "subscriptions" ? (
              <>
                <div className="px-3">
                  <div className="rounded-xl border border-[#e5ebf4] bg-[#f8faff] p-3">
                    <p className="text-[11px] text-[#6e7b90]">
                      이번 달 예상 구독 결제
                    </p>
                    <p className="mt-1 text-[18px] font-semibold text-[#1f2839]">
                      {personalizedSubscriptionTotalLabel}
                    </p>
                    <p className="mt-1 text-[11px] text-[#8a94a7]">
                      {PERSONALIZED_SUBSCRIPTIONS.length}개 서비스 자동 결제 예정
                    </p>
                  </div>
                </div>

                <div className="soft-scroll mt-3 flex-1 overflow-y-auto px-3 pb-3">
                  <div className="space-y-2">
                    {PERSONALIZED_SUBSCRIPTIONS.map((subscription) => (
                      <article
                        className="rounded-xl border border-[#e5ebf4] bg-white p-3"
                        key={subscription.id}
                      >
                        <div className="flex items-start justify-between gap-2">
                          <div className="flex min-w-0 items-center gap-2">
                            <SubscriptionServiceIcon
                              service={subscription.service}
                            />
                            <div className="min-w-0">
                              <p className="truncate text-[12px] font-semibold text-[#1f2839]">
                                {subscription.serviceLabel}
                              </p>
                              <p className="truncate text-[11px] text-[#7b879b]">
                                {subscription.planLabel}
                              </p>
                            </div>
                          </div>
                          <p className="shrink-0 text-[12px] font-semibold text-[#1f2839]">
                            ₩{new Intl.NumberFormat("ko-KR").format(subscription.monthlyPrice)}
                          </p>
                        </div>

                        <dl className="mt-2 grid grid-cols-[42px_1fr] gap-x-2 gap-y-1 text-[11px]">
                          <dt className="text-[#8a94a7]">등록일</dt>
                          <dd className="text-[#4f5d78]">{subscription.registeredAt}</dd>
                          <dt className="text-[#8a94a7]">해지일</dt>
                          <dd className="text-[#4f5d78]">{subscription.cancelAt}</dd>
                        </dl>

                        <p className="mt-2 rounded-md bg-[#f7f9fc] px-2 py-1 text-[10px] text-[#6e7b90]">
                          결제수단 {subscription.paymentMethod}
                        </p>
                      </article>
                    ))}
                  </div>
                </div>
              </>
            ) : (
              <div className="px-3 pb-3">
                <div className="rounded-xl border border-[#e5ebf4] bg-[#f8faff] p-3">
                  <p className="text-[12px] font-semibold text-[#1f2839]">
                    {activeSidebarItem.actionLabel}
                  </p>
                  <p className="mt-1 text-[11px] leading-5 text-[#667389]">
                    {activeSidebarItem.description}
                  </p>
                </div>
              </div>
            )}
          </div>
        </div>

        <div
          className="absolute inset-y-0 right-0 z-10 flex flex-col bg-[var(--sidebar-surface)] px-2 py-3"
          style={{ width: SIDEBAR_RAIL_WIDTH }}
        >
          <div className="flex justify-center">
            <button
              aria-label={sidebarExpanded ? "사이드바 접기" : "사이드바 펼치기"}
              className="inline-flex items-center justify-center rounded-[8px] bg-[#f4f7fc] px-3 py-1.5 text-[#4f5d78] hover:bg-[#e9eef7]"
              onClick={() => setSidebarExpanded((value) => !value)}
              type="button"
            >
              <ChevronRight
                className={`h-4 w-4 transition-transform duration-300 ease-out ${
                  sidebarExpanded ? "rotate-0" : "-rotate-180"
                }`}
                strokeWidth={2}
              />
            </button>
          </div>

          <hr className="my-3 border-0 border-t border-[#e5ebf4]" />

          <nav className="space-y-2">
            {SIDEBAR_ITEMS.map((item) => (
              <button
                className={`flex w-full flex-col items-center justify-center gap-1 rounded-[8px] px-1 py-2 transition ${
                  activeSidebarItemId === item.id
                    ? "bg-[#edf2ff] text-[#1f2839]"
                    : "text-[#667389] hover:bg-[#f3f6fb]"
                }`}
                key={item.id}
                onClick={() => {
                  if (sidebarExpanded && activeSidebarItemId === item.id) {
                    setSidebarExpanded(false);
                    return;
                  }

                  setActiveSidebarItemId(item.id);
                  if (!sidebarExpanded) {
                    setSidebarExpanded(true);
                  }
                }}
                type="button"
              >
                <span className="inline-flex h-8 w-8 shrink-0 items-center justify-center rounded-lg bg-[#f5f7fb]">
                  <SidebarIcon id={item.id} />
                </span>
                <span className="max-w-full truncate text-center text-[10px] font-semibold leading-none">
                  {item.label}
                </span>
              </button>
            ))}
          </nav>
        </div>
      </aside>

      {data ? <MobileSavingBar potentialSavings={data.summary.potentialSavings} /> : null}
    </div>
  );
}
