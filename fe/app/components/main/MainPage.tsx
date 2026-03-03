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
  | "diagnosis"
  | "autopsy"
  | "chatbot";

interface SidebarItem {
  actionLabel: string;
  description: string;
  id: SidebarItemId;
  label: string;
}

const SIDEBAR_ITEMS: SidebarItem[] = [
  {
    actionLabel: "요약 보기",
    description: "이번 달 소비 흐름을 빠르게 확인합니다.",
    id: "overview",
    label: "개요",
  },
  {
    actionLabel: "패턴 보기",
    description: "AI가 포착한 소비 패턴과 이상 징후를 확인합니다.",
    id: "insights",
    label: "인사이트",
  },
  {
    actionLabel: "진단 보기",
    description: "누적 소비 데이터 기반 소비 체질 유형을 진단합니다.",
    id: "diagnosis",
    label: "체질",
  },
  {
    actionLabel: "부검 보기",
    description: "이번 달 소비를 포렌식 스타일로 분석합니다.",
    id: "autopsy",
    label: "부검",
  },
  {
    actionLabel: "상담 시작",
    description: "AI 챗봇에게 내 소비에 대해 질문합니다.",
    id: "chatbot",
    label: "AI상담",
  },
];

const SIDEBAR_RAIL_WIDTH = 68;
const SIDEBAR_PANEL_WIDTH = 300;
const HOVER_SELECT_DELAY_MS = 220;


function SidebarIcon({ id }: { id: SidebarItemId }) {
  const iconClassName = "h-4 w-4 text-[#3a4660]";

  if (id === "overview") {
    return <LayoutGrid className={iconClassName} strokeWidth={1.8} />;
  }

  if (id === "insights") {
    return <ChartNoAxesCombined className={iconClassName} strokeWidth={1.8} />;
  }

  if (id === "diagnosis") {
    return <WalletCards className={iconClassName} strokeWidth={1.8} />;
  }

  if (id === "autopsy") {
    return <BellRing className={iconClassName} strokeWidth={1.8} />;
  }

  return <ListChecks className={iconClassName} strokeWidth={1.8} />;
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

            {(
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

      {data ? <MobileSavingBar totalSpent={data.summary.totalSpent} /> : null}
    </div>
  );
}
