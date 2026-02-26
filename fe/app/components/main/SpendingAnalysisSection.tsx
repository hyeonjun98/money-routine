import { CalendarDays, ChevronUp, List } from "lucide-react";
import Image from "next/image";
import { useEffect, useMemo, useRef, useState } from "react";
import type { SpendingItem } from "@/app/types/finance";
import type { CategoryTab } from "./helpers";
import { formatShortDate, formatWon, getSavingOpportunity } from "./helpers";

type SpendingViewMode = "list" | "calendar";

interface CalendarCell {
  date: Date;
  inCurrentMonth: boolean;
  isToday: boolean;
  key: string;
}

interface SpendingAnalysisSectionProps {
  category: CategoryTab;
  categoryTabs: CategoryTab[];
  filteredSavingTotal: number;
  filteredSpendings: SpendingItem[];
  onSpendingHoverEnd: () => void;
  onSpendingHoverStart: (spendingId: string) => void;
  onSpendingSelect: (spendingId: string) => void;
  onCategoryChange: (tab: CategoryTab) => void;
  selectedSpendingId: string | null;
}

const WEEKDAY_LABELS = ["일", "월", "화", "수", "목", "금", "토"] as const;
const MERCHANT_LOGO_MAP: Record<string, string> = {
  "네이버쇼핑": "/company-logo/naver-shopping.svg",
  "네이버페이 택시": "/company-logo/naver-pay.svg",
  "넷플릭스": "/company-logo/netflix.svg",
  "메가박스 잠실": "/company-logo/megabox.svg",
  "무신사": "/company-logo/musinsa.svg",
  "배달의민족": "/company-logo/baemin.svg",
  "스타벅스 문정역점": "/company-logo/starbucks.svg",
  "올리브영": "/company-logo/oliveyoung.svg",
  "유튜브 프리미엄": "/company-logo/youtube-premium.svg",
  "이마트 트레이더스": "/company-logo/emart-traders.svg",
  "쿠팡 생필품": "/company-logo/coupang.svg",
  "쿠팡로켓프레시": "/company-logo/coupang.svg",
  "쿠팡이츠": "/company-logo/coupang-eats.svg",
  "클래스101": "/company-logo/class101.svg",
  "ChatGPT Plus": "/company-logo/chatgpt-plus.svg",
  "GS25 편의점": "/company-logo/gs25.svg",
};

function MerchantLogo({ merchant }: { merchant: string }) {
  const logoSrc = MERCHANT_LOGO_MAP[merchant];

  if (!logoSrc) {
    return (
      <span className="inline-flex h-7 w-7 shrink-0 items-center justify-center rounded-full bg-[#eef2f8] text-[11px] font-semibold text-[#3b4861]">
        {merchant.slice(0, 1)}
      </span>
    );
  }

  return (
    <span className="inline-flex h-7 w-7 shrink-0 items-center justify-center overflow-hidden rounded-full border border-[#dce4f3] bg-white">
      <Image
        alt={`${merchant} logo`}
        className="h-full w-full object-cover"
        height={28}
        src={logoSrc}
        width={28}
      />
    </span>
  );
}

function parseDateOnly(value: string): Date {
  const [year, month, day] = value.split("-").map(Number);
  return new Date(year, month - 1, day);
}

function toDateKey(date: Date): string {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
}

function buildCalendarWeeks(params: {
  month: number;
  today: Date;
  year: number;
}): CalendarCell[][] {
  const monthStart = new Date(params.year, params.month - 1, 1);
  const monthEnd = new Date(params.year, params.month, 0);
  const calendarStart = new Date(monthStart);
  const calendarEnd = new Date(monthEnd);
  const todayKey = toDateKey(params.today);

  calendarStart.setDate(monthStart.getDate() - monthStart.getDay());
  calendarEnd.setDate(monthEnd.getDate() + (6 - monthEnd.getDay()));

  const cells: CalendarCell[] = [];
  for (
    let cursor = new Date(calendarStart);
    cursor <= calendarEnd;
    cursor.setDate(cursor.getDate() + 1)
  ) {
    const day = new Date(
      cursor.getFullYear(),
      cursor.getMonth(),
      cursor.getDate(),
    );
    cells.push({
      date: day,
      inCurrentMonth: day.getMonth() === monthStart.getMonth(),
      isToday: toDateKey(day) === todayKey,
      key: toDateKey(day),
    });
  }

  const weeks: CalendarCell[][] = [];
  for (let index = 0; index < cells.length; index += 7) {
    weeks.push(cells.slice(index, index + 7));
  }

  return weeks;
}

function buildIncomeMap(params: { month: number; year: number }): Map<string, number> {
  const map = new Map<string, number>();
  const daysInMonth = new Date(params.year, params.month, 0).getDate();
  const monthToken = String(params.month).padStart(2, "0");
  const payday = Math.min(5, daysInMonth);
  const sideIncomeDay = Math.min(21, daysInMonth);

  map.set(
    `${params.year}-${monthToken}-${String(payday).padStart(2, "0")}`,
    2800000,
  );
  map.set(
    `${params.year}-${monthToken}-${String(sideIncomeDay).padStart(2, "0")}`,
    320000,
  );
  return map;
}

export default function SpendingAnalysisSection({
  category,
  categoryTabs,
  filteredSavingTotal,
  filteredSpendings,
  onSpendingHoverEnd,
  onSpendingHoverStart,
  onSpendingSelect,
  onCategoryChange,
  selectedSpendingId,
}: SpendingAnalysisSectionProps) {
  const [viewMode, setViewMode] = useState<SpendingViewMode>("list");
  const [selectedCalendarDate, setSelectedCalendarDate] = useState("");
  const [isWeekListCollapsed, setIsWeekListCollapsed] = useState(false);
  const autoSelectedWeekKeyRef = useRef<string | null>(null);
  const categoryToggleRef = useRef<HTMLDivElement | null>(null);
  const categoryButtonRefs = useRef<Record<string, HTMLButtonElement | null>>({});
  const [categoryHighlightStyle, setCategoryHighlightStyle] = useState({
    left: 0,
    width: 0,
  });
  const today = useMemo(() => {
    const now = new Date();
    return new Date(now.getFullYear(), now.getMonth(), now.getDate());
  }, []);

  useEffect(() => {
    const updateCategoryHighlight = () => {
      const toggleContainer = categoryToggleRef.current;
      const activeButton = categoryButtonRefs.current[category];

      if (!toggleContainer || !activeButton) {
        return;
      }

      const nextLeft = activeButton.offsetLeft;
      const nextWidth = activeButton.offsetWidth;

      setCategoryHighlightStyle((currentStyle) => {
        if (
          currentStyle.left === nextLeft &&
          currentStyle.width === nextWidth
        ) {
          return currentStyle;
        }

        return {
          left: nextLeft,
          width: nextWidth,
        };
      });
    };

    updateCategoryHighlight();

    if (typeof ResizeObserver === "undefined") {
      window.addEventListener("resize", updateCategoryHighlight);
      return () => {
        window.removeEventListener("resize", updateCategoryHighlight);
      };
    }

    const observer = new ResizeObserver(() => {
      updateCategoryHighlight();
    });

    if (categoryToggleRef.current) {
      observer.observe(categoryToggleRef.current);
    }

    Object.values(categoryButtonRefs.current).forEach((button) => {
      if (button) {
        observer.observe(button);
      }
    });

    return () => {
      observer.disconnect();
    };
  }, [category, categoryTabs]);

  const calendarAnchorDate = useMemo(() => {
    if (filteredSpendings.length > 0) {
      return parseDateOnly(filteredSpendings[0].date);
    }

    return today;
  }, [filteredSpendings, today]);

  const displayYear = calendarAnchorDate.getFullYear();
  const displayMonth = calendarAnchorDate.getMonth() + 1;
  const monthPrefix = `${displayYear}-${String(displayMonth).padStart(2, "0")}`;
  const todayKey = toDateKey(today);

  const calendarWeeks = useMemo(
    () => buildCalendarWeeks({ month: displayMonth, today, year: displayYear }),
    [displayMonth, displayYear, today],
  );

  const dailyExpenseMap = useMemo(() => {
    const map = new Map<string, number>();
    filteredSpendings.forEach((spending) => {
      map.set(spending.date, (map.get(spending.date) ?? 0) + spending.paidAmount);
    });
    return map;
  }, [filteredSpendings]);

  const dailyIncomeMap = useMemo(
    () => buildIncomeMap({ month: displayMonth, year: displayYear }),
    [displayMonth, displayYear],
  );

  const defaultCalendarDate = useMemo(() => {
    if (todayKey.startsWith(monthPrefix)) {
      return todayKey;
    }

    const latestSpending = [...filteredSpendings].sort((left, right) =>
      right.date.localeCompare(left.date),
    )[0];

    if (latestSpending) {
      return latestSpending.date;
    }

    return `${monthPrefix}-01`;
  }, [filteredSpendings, monthPrefix, todayKey]);

  const resolvedSelectedCalendarDate = selectedCalendarDate.startsWith(monthPrefix)
    ? selectedCalendarDate
    : defaultCalendarDate;

  const selectedWeekIndex = useMemo(() => {
    const weekBySelectedDate = calendarWeeks.findIndex((week) =>
      week.some((day) => day.key === resolvedSelectedCalendarDate),
    );

    if (weekBySelectedDate >= 0) {
      return weekBySelectedDate;
    }

    const weekByDefaultDate = calendarWeeks.findIndex((week) =>
      week.some((day) => day.key === defaultCalendarDate),
    );

    if (weekByDefaultDate >= 0) {
      return weekByDefaultDate;
    }

    return 0;
  }, [calendarWeeks, defaultCalendarDate, resolvedSelectedCalendarDate]);

  const activeWeekDays = useMemo(
    () => calendarWeeks[selectedWeekIndex] ?? [],
    [calendarWeeks, selectedWeekIndex],
  );
  const activeWeekSpendings = useMemo(() => {
    const weekDateSet = new Set(activeWeekDays.map((day) => day.key));
    return filteredSpendings
      .filter((item) => weekDateSet.has(item.date))
      .sort((left, right) => {
        if (left.date === right.date) {
          return right.paidAmount - left.paidAmount;
        }
        return right.date.localeCompare(left.date);
      });
  }, [activeWeekDays, filteredSpendings]);
  const activeWeekSpendingGroups = useMemo(() => {
    const groupedByDate = new Map<string, SpendingItem[]>();

    activeWeekSpendings.forEach((item) => {
      const items = groupedByDate.get(item.date) ?? [];
      items.push(item);
      groupedByDate.set(item.date, items);
    });

    return Array.from(groupedByDate.entries()).map(([date, items]) => ({
      date,
      items,
      totalPaidAmount: items.reduce((sum, spending) => sum + spending.paidAmount, 0),
    }));
  }, [activeWeekSpendings]);

  const activeWeekRangeLabel = useMemo(() => {
    if (activeWeekDays.length === 0) {
      return "";
    }
    return `${formatShortDate(activeWeekDays[0].key)} ~ ${formatShortDate(
      activeWeekDays[activeWeekDays.length - 1].key,
    )}`;
  }, [activeWeekDays]);

  useEffect(() => {
    if (viewMode !== "calendar" || isWeekListCollapsed) {
      return;
    }

    const topSpending = activeWeekSpendings[0];
    if (!topSpending) {
      return;
    }

    const autoSelectKey = `${monthPrefix}-${selectedWeekIndex}-${topSpending.id}`;
    if (autoSelectedWeekKeyRef.current === autoSelectKey) {
      return;
    }

    onSpendingSelect(topSpending.id);
    autoSelectedWeekKeyRef.current = autoSelectKey;
  }, [
    activeWeekSpendings,
    isWeekListCollapsed,
    monthPrefix,
    onSpendingSelect,
    selectedWeekIndex,
    viewMode,
  ]);

  const handleCalendarDateClick = (dateKey: string) => {
    const isSameDate = dateKey === resolvedSelectedCalendarDate;
    setSelectedCalendarDate(dateKey);
    if (isSameDate) {
      setIsWeekListCollapsed((current) => !current);
    } else {
      setIsWeekListCollapsed(false);
    }
    autoSelectedWeekKeyRef.current = null;
  };

  const handleCollapseWeekList = () => {
    setIsWeekListCollapsed(true);
    autoSelectedWeekKeyRef.current = null;
  };

  const handleSpendingItemClick = (item: SpendingItem) => {
    setSelectedCalendarDate(item.date);
    setIsWeekListCollapsed(false);
    autoSelectedWeekKeyRef.current = null;
    onSpendingSelect(item.id);
  };

  return (
    <article className="rounded-[14px] bg-white">
      <div className="px-4 py-4 md:px-5">
        <div className="flex flex-wrap items-end justify-between gap-3">
          <div>
            <h2 className="text-[18px] font-semibold tracking-[-0.02em] text-[#1f2839]">
              이번 달 소비 분석
            </h2>
            <p className="mt-1 text-[12px] text-[#6f7b90]">
              GPT 평균가와 실제 결제를 비교해 건별 절약 포인트를 계산합니다.
            </p>
          </div>
          <p className="rounded-full bg-[#edf2ff] px-3 py-1 text-[12px] font-semibold text-[#3554b8]">
            선택 카테고리 절약 가능 {formatWon(filteredSavingTotal)}
          </p>
        </div>

        <div className="mt-3 flex flex-wrap items-center gap-2">
          <div
            className="relative flex flex-nowrap items-center gap-0.5 rounded-[10px] bg-[var(--bg)] p-0.5"
            ref={categoryToggleRef}
          >
            <span
              aria-hidden="true"
              className={`pointer-events-none absolute bottom-0.5 left-0 top-0.5 rounded-[8px] bg-white shadow-sm transition-[transform,width,opacity] duration-300 ease-out ${
                categoryHighlightStyle.width > 0 ? "opacity-100" : "opacity-0"
              }`}
              style={{
                transform: `translate3d(${categoryHighlightStyle.left}px, 0, 0)`,
                width: `${categoryHighlightStyle.width}px`,
              }}
            />
            {categoryTabs.map((tab) => (
              <button
                className={`relative z-10 inline-flex items-center justify-center rounded-[8px] px-2.5 py-1 text-[11px] leading-none transition-colors duration-300 ${
                  tab === category
                    ? "font-bold text-black"
                    : "font-medium text-[#677489] hover:text-[#4b596f]"
                }`}
                key={tab}
                ref={(node) => {
                  categoryButtonRefs.current[tab] = node;
                }}
                onClick={() => onCategoryChange(tab)}
                type="button"
              >
                {tab}
              </button>
            ))}
          </div>
          <div className="relative ml-auto grid grid-cols-2 overflow-hidden rounded-[9px] border border-[#dfe4ec] bg-[var(--bg)] p-0.5">
            <span
              aria-hidden="true"
              className={`pointer-events-none absolute bottom-0.5 left-0.5 top-0.5 rounded-[7px] bg-white shadow-sm transition-transform duration-300 ease-out ${
                viewMode === "calendar" ? "translate-x-full" : "translate-x-0"
              }`}
              style={{ width: "calc(50% - 2px)" }}
            />
            <button
              aria-label="리스트 보기"
              className={`relative z-10 inline-flex items-center justify-center gap-1 rounded-[7px] px-2 py-1 text-[10px] font-semibold transition-colors duration-300 ${
                viewMode === "list"
                  ? "text-[#2f3a4d]"
                  : "text-[#6a7589] hover:text-[#4b596f]"
              }`}
              onClick={() => setViewMode("list")}
              type="button"
            >
              <List className="h-3 w-3" strokeWidth={2} />
              리스트
            </button>
            <button
              aria-label="달력 보기"
              className={`relative z-10 inline-flex items-center justify-center gap-1 rounded-[7px] px-2 py-1 text-[10px] font-semibold transition-colors duration-300 ${
                viewMode === "calendar"
                  ? "text-[#2f3a4d]"
                  : "text-[#6a7589] hover:text-[#4b596f]"
              }`}
              onClick={() => {
                setViewMode("calendar");
                setIsWeekListCollapsed(false);
                autoSelectedWeekKeyRef.current = null;
              }}
              type="button"
            >
              <CalendarDays className="h-3 w-3" strokeWidth={2} />
              달력
            </button>
          </div>
        </div>

        {viewMode === "list" ? (
          <p className="mt-2 text-[11px] text-[#7d879b]">
            행에 커서를 잠시 머무르면 우측 상세 분석이 업데이트됩니다.
          </p>
        ) : (
          <p className="mt-2 text-[11px] text-[#7d879b]">
            날짜를 선택하면 해당 주차 소비가 달력 아래에 열리고, 가장 최신 소비가 자동
            선택됩니다.
          </p>
        )}
      </div>

      <hr className="border-0 border-t border-[#edf1f6]" />

      {viewMode === "list" ? (
        <div className="soft-scroll overflow-x-auto px-5 pb-4 pt-3 md:px-6">
          <table className="w-full min-w-[820px] border-separate border-spacing-y-1 text-left">
            <thead>
              <tr className="text-[11px] text-[#8a94a7]">
                <th className="py-3 pr-3 font-medium">순위</th>
                <th className="py-3 pr-3 font-medium">결제일</th>
                <th className="py-3 pr-3 font-medium">결제처</th>
                <th className="py-3 pr-3 font-medium">카테고리</th>
                <th className="py-3 pr-3 font-medium">결제 금액</th>
                <th className="py-3 pr-3 font-medium">GPT 평균가</th>
                <th className="py-3 pr-3 font-medium">절약 가능</th>
                <th className="py-3 font-medium">결제수단</th>
              </tr>
            </thead>
            <tbody>
              {filteredSpendings.map((item, index) => {
                const savingOpportunity = getSavingOpportunity(item);

                return (
                  <tr
                    className={`cursor-pointer text-[13px] text-[#2c3548] transition-colors ${
                      selectedSpendingId === item.id
                        ? "bg-[#f7f8fa]"
                        : "hover:bg-[#eceff3]"
                    }`}
                    key={item.id}
                    onClick={() => handleSpendingItemClick(item)}
                    onMouseEnter={() => onSpendingHoverStart(item.id)}
                    onMouseLeave={onSpendingHoverEnd}
                  >
                    <td className="rounded-l-[10px] py-3 pl-4 pr-3 font-semibold text-[#6e7789]">
                      {index + 1}
                    </td>
                    <td className="px-3 py-3 text-[#5f6a7f]">
                      {formatShortDate(item.date)}
                    </td>
                    <td className="px-3 py-3">
                      <div className="flex items-center gap-2">
                        <MerchantLogo merchant={item.merchant} />
                        <div>
                          <p className="font-semibold text-[#1f2839]">{item.merchant}</p>
                          <p className="text-[11px] text-[#7c879a]">{item.note}</p>
                        </div>
                      </div>
                    </td>
                    <td className="px-3 py-3">
                      <span className="rounded-full bg-[#f3f6fb] px-2 py-1 text-[11px] font-medium text-[#637086]">
                        {item.category}
                      </span>
                    </td>
                    <td className="px-3 py-3 font-semibold text-[#2b3448]">
                      {formatWon(item.paidAmount)}
                    </td>
                    <td className="px-3 py-3 text-[#5f6a7f]">
                      {formatWon(item.averagePrice)}
                    </td>
                    <td className="px-3 py-3">
                      {savingOpportunity > 0 ? (
                        <span className="rounded-md bg-[#fff1f0] px-2 py-1 text-[11px] font-semibold text-[#d2574f]">
                          {formatWon(savingOpportunity)}
                        </span>
                      ) : (
                        <span className="rounded-md bg-[#edf7f2] px-2 py-1 text-[11px] font-semibold text-[#2d7c5a]">
                          적정 구매
                        </span>
                      )}
                    </td>
                    <td className="rounded-r-[10px] py-3 pl-3 pr-4 text-[#5f6a7f]">
                      {item.paymentMethod}
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>

          <p className="pt-3 text-[11px] text-[#8893a6]">
            평균가는 동일/유사 상품 30일 가격분포를 기반으로 추정된 목업 데이터입니다.
          </p>
        </div>
      ) : (
        <div className="px-5 pb-4 pt-3 md:px-6">
          <div className="rounded-[12px] border border-[#e7edf8] bg-white p-3">
            <div className="grid grid-cols-7 gap-2 text-center text-[11px] font-medium text-[#8a94a7]">
              {WEEKDAY_LABELS.map((label) => (
                <p key={label}>{label}</p>
              ))}
            </div>

            <div className="mt-2 space-y-2">
              {calendarWeeks.map((week, weekIndex) => {
                const isActiveWeek = weekIndex === selectedWeekIndex;
                const showWeekList = isActiveWeek && !isWeekListCollapsed;

                return (
                  <div className="space-y-2" key={week[0]?.key ?? `week-${weekIndex}`}>
                    <div className="grid grid-cols-7 gap-2">
                      {week.map((day) => {
                        const expense = dailyExpenseMap.get(day.key) ?? 0;
                        const income = dailyIncomeMap.get(day.key) ?? 0;
                        const isSelectedDate =
                          day.key === resolvedSelectedCalendarDate;

                        return (
                          <button
                            className={`min-h-[68px] rounded-[10px] px-1.5 py-1.5 transition ${
                              isSelectedDate
                                ? "bg-[#f7f8fa]"
                                : day.inCurrentMonth
                                  ? "bg-white hover:bg-[#f3f6fb]"
                                  : "bg-[#f8fafd] text-[#9ba5b8]"
                            }`}
                            key={day.key}
                            onClick={() => handleCalendarDateClick(day.key)}
                            type="button"
                          >
                            <p
                              className={`text-center text-[12px] font-semibold ${
                                isSelectedDate
                                  ? "text-[#1f2839]"
                                  : day.isToday
                                    ? "text-[#2a4db4]"
                                    : day.inCurrentMonth
                                    ? "text-[#1f2839]"
                                    : "text-[#8f9ab0]"
                              }`}
                            >
                              {day.date.getDate()}
                            </p>
                            {income > 0 || expense > 0 ? (
                              <div className="mt-1">
                                {income > 0 ? (
                                  <p className="text-center text-[9px] leading-4 text-[#ca4f47]">
                                    +{formatWon(income)}
                                  </p>
                                ) : null}
                                {expense > 0 ? (
                                  <p className="text-center text-[9px] leading-4 text-[#2e5fce]">
                                    -{formatWon(expense)}
                                  </p>
                                ) : null}
                              </div>
                            ) : null}
                          </button>
                        );
                      })}
                    </div>

                    <div
                      className={`grid transition-[grid-template-rows,opacity,transform] duration-300 ease-out ${
                        showWeekList
                          ? "grid-rows-[1fr] translate-y-0 opacity-100"
                          : "pointer-events-none grid-rows-[0fr] -translate-y-2 opacity-0"
                      }`}
                    >
                      <div className="min-h-0 overflow-hidden">
                        <div className="rounded-[12px] border border-[#dfe8f7] bg-white p-3">
                        <div className="flex items-center justify-between gap-3">
                          <p className="text-[12px] font-semibold text-[#1f2839]">
                            {activeWeekRangeLabel} 소비 내역
                          </p>
                          <button
                            className="inline-flex items-center gap-1 rounded-[8px] bg-[#f4f7fb] px-2 py-1 text-[11px] font-semibold text-[#5a6881] hover:bg-[#e9eef6]"
                            onClick={handleCollapseWeekList}
                            type="button"
                          >
                            <ChevronUp className="h-3.5 w-3.5" strokeWidth={2} />
                            리스트 접기
                          </button>
                        </div>

                        {activeWeekSpendingGroups.length > 0 ? (
                          <div className="mt-2 space-y-2">
                            {activeWeekSpendingGroups.map((group) => {
                              const isSelectedDateGroup =
                                group.date === resolvedSelectedCalendarDate;

                              return (
                                <section
                                  className="px-0.5 py-1"
                                  key={group.date}
                                >
                                  <div className="flex items-center justify-between gap-2 px-0.5">
                                    <p
                                      className={`text-[11px] font-semibold ${
                                        isSelectedDateGroup
                                          ? "text-[#2a4db4]"
                                          : "text-[#55647d]"
                                      }`}
                                    >
                                      {formatShortDate(group.date)}
                                    </p>
                                    <p className="text-[10px] text-[#7e8aa0]">
                                      총 {formatWon(group.totalPaidAmount)} · {group.items.length}건
                                    </p>
                                  </div>

                                  <ul className="mt-1.5 space-y-1.5">
                                    {group.items.map((item) => {
                                      const saving = getSavingOpportunity(item);
                                      const isSelectedSpending =
                                        selectedSpendingId === item.id;
                                      return (
                                        <li key={item.id}>
                                          <button
                                            className={`flex w-full items-center justify-between gap-3 rounded-[10px] px-3 py-2 text-left transition ${
                                              isSelectedSpending
                                                ? "bg-[#f7f8fa]"
                                                : "bg-white hover:bg-[#eceff3]"
                                            }`}
                                            onClick={() => handleSpendingItemClick(item)}
                                            onMouseEnter={() => onSpendingHoverStart(item.id)}
                                            onMouseLeave={onSpendingHoverEnd}
                                            type="button"
                                          >
                                            <div className="min-w-0">
                                              <div className="flex items-center gap-2">
                                                <MerchantLogo merchant={item.merchant} />
                                                <div className="min-w-0">
                                                  <p className="truncate text-[12px] font-semibold text-[#1f2839]">
                                                    {item.merchant}
                                                  </p>
                                                  <p className="mt-0.5 text-[11px] text-[#74819a]">
                                                    {formatShortDate(item.date)} | {item.category}
                                                  </p>
                                                </div>
                                              </div>
                                            </div>
                                            <div className="shrink-0 text-right">
                                              <p
                                                className={`text-[12px] font-semibold ${
                                                  isSelectedSpending
                                                    ? "text-[#2a4db4]"
                                                    : "text-[#2b3448]"
                                                }`}
                                              >
                                                {formatWon(item.paidAmount)}
                                              </p>
                                              <p
                                                className={`text-[11px] font-semibold ${
                                                  saving > 0
                                                    ? "text-[#c9554d]"
                                                    : "text-[#2d7c5a]"
                                                }`}
                                              >
                                                {saving > 0
                                                  ? `절약 ${formatWon(saving)}`
                                                  : "적정 구매"}
                                              </p>
                                            </div>
                                          </button>
                                        </li>
                                      );
                                    })}
                                  </ul>
                                </section>
                              );
                            })}
                          </div>
                        ) : (
                          <p className="mt-2 rounded-[10px] bg-white px-3 py-2 text-[12px] text-[#6b7890]">
                            선택한 주차에 결제 내역이 없습니다.
                          </p>
                        )}
                        </div>
                      </div>
                    </div>
                  </div>
                );
              })}
            </div>
          </div>

          <p className="pt-3 text-[11px] text-[#8893a6]">
            달력은 해당 월의 일자별 소득/소비 흐름과 선택 주차 결제 목록을 함께 보여줍니다.
          </p>
        </div>
      )}
    </article>
  );
}
