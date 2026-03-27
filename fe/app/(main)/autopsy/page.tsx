'use client';

import { useState } from 'react';
import { FileSearch, TrendingUp, TrendingDown, AlertCircle, ChevronDown, ChevronUp } from 'lucide-react';
import { useAutopsyList, useCreateAutopsy } from '@/app/hooks/useAutopsy';
import { useAutopsyReport } from '@/app/hooks/useAutopsy';
import type { AutopsyReport, SuspectProfile, EvidenceAnalysis, TimelineEntry } from '@/app/types/autopsy';
import { formatCurrency } from '@/app/lib/formatCurrency';
import { getCurrentYearMonth } from '@/app/lib/formatDate';

function MonthPicker({ value, onChange }: { value: string; onChange: (v: string) => void }) {
  return (
    <input
      type="month"
      value={value}
      onChange={(e) => onChange(e.target.value)}
      className="rounded-lg border border-[var(--line)] bg-white px-3 py-1.5 text-sm text-[var(--text-main)] focus:outline-none focus:ring-2 focus:ring-[var(--brand)]"
    />
  );
}

function SuspectProfileList({ raw }: { raw: string }) {
  let profiles: SuspectProfile[] = [];
  try { profiles = JSON.parse(raw); } catch { return null; }

  return (
    <div className="space-y-2">
      {profiles.map((p) => (
        <div key={p.categoryId} className="flex items-center gap-3">
          <span className="w-20 shrink-0 text-xs text-[var(--text-sub)]">{p.categoryName}</span>
          <div className="flex-1 h-2 rounded-full bg-[var(--sidebar-surface)] overflow-hidden">
            <div
              className="h-full rounded-full bg-[var(--brand)] opacity-80"
              style={{ width: `${Math.min(p.percent, 100)}%` }}
            />
          </div>
          <span className="w-16 text-right text-xs font-medium text-[var(--text-main)]">{p.percent.toFixed(1)}%</span>
          <span className="w-24 text-right text-xs text-[var(--text-sub)]">{formatCurrency(p.amount)}</span>
        </div>
      ))}
    </div>
  );
}

function TopSpendingList({ raw }: { raw: string }) {
  let analysis: EvidenceAnalysis | null = null;
  try { analysis = JSON.parse(raw); } catch { return null; }
  if (!analysis) return null;

  return (
    <div className="space-y-2">
      {analysis.topSpending.map((item, i) => (
        <div key={i} className="flex items-center justify-between rounded-lg border border-[var(--line)] px-3 py-2">
          <div>
            <p className="text-sm font-medium text-[var(--text-main)]">{item.merchant}</p>
            <p className="text-xs text-[var(--text-sub)]">{item.date} · {item.category}</p>
          </div>
          <span className="text-sm font-bold text-[var(--text-main)]">{formatCurrency(item.amount)}</span>
        </div>
      ))}
    </div>
  );
}

function ReportDetail({ report }: { report: AutopsyReport }) {
  const changeRate = report.prevMonthSpent && report.prevMonthSpent > 0
    ? ((report.totalSpent - report.prevMonthSpent) / report.prevMonthSpent) * 100
    : null;

  return (
    <div className="space-y-4">
      {/* 요약 통계 */}
      <div className="grid grid-cols-2 gap-3 sm:grid-cols-4">
        <div className="rounded-xl bg-[var(--sidebar-surface)] px-4 py-3">
          <p className="text-xs text-[var(--text-sub)]">총 지출</p>
          <p className="mt-1 text-lg font-bold text-[var(--text-main)]">{formatCurrency(report.totalSpent)}</p>
        </div>
        <div className="rounded-xl bg-[var(--sidebar-surface)] px-4 py-3">
          <p className="text-xs text-[var(--text-sub)]">결제 건수</p>
          <p className="mt-1 text-lg font-bold text-[var(--text-main)]">{report.transactionCount}건</p>
        </div>
        {report.prevMonthSpent != null && (
          <div className="rounded-xl bg-[var(--sidebar-surface)] px-4 py-3">
            <p className="text-xs text-[var(--text-sub)]">전월 지출</p>
            <p className="mt-1 text-lg font-bold text-[var(--text-main)]">{formatCurrency(report.prevMonthSpent)}</p>
          </div>
        )}
        {changeRate !== null && (
          <div className={`rounded-xl px-4 py-3 ${changeRate > 0 ? 'bg-red-50' : 'bg-green-50'}`}>
            <p className="text-xs text-[var(--text-sub)]">전월 대비</p>
            <p className={`mt-1 flex items-center gap-1 text-lg font-bold ${changeRate > 0 ? 'text-red-600' : 'text-green-600'}`}>
              {changeRate > 0
                ? <TrendingUp className="h-4 w-4" />
                : <TrendingDown className="h-4 w-4" />}
              {Math.abs(changeRate).toFixed(1)}%
            </p>
          </div>
        )}
      </div>

      {/* 수사 결과 요약 */}
      {report.caseSummary && (
        <div className="rounded-xl bg-[#edf2ff] px-4 py-3">
          <p className="text-xs font-semibold text-[var(--brand)] mb-1">사건 요약</p>
          <p className="text-sm text-[var(--text-main)]">{report.caseSummary}</p>
        </div>
      )}

      {/* 용의자 프로파일 (카테고리 지출) */}
      {report.suspectProfiles && (
        <div>
          <p className="mb-2 text-xs font-semibold text-[var(--text-sub)] uppercase tracking-wide">용의자 프로파일 (지출 카테고리)</p>
          <SuspectProfileList raw={report.suspectProfiles} />
        </div>
      )}

      {/* TOP 5 지출 */}
      {report.evidenceAnalysis && (
        <div>
          <p className="mb-2 text-xs font-semibold text-[var(--text-sub)] uppercase tracking-wide">핵심 증거 (TOP 5 지출)</p>
          <TopSpendingList raw={report.evidenceAnalysis} />
        </div>
      )}

      {/* 수사 소견 */}
      {report.investigationResult && (
        <div className="rounded-xl border border-[var(--line)] px-4 py-3">
          <p className="text-xs font-semibold text-[var(--text-sub)] mb-1">수사 소견</p>
          <p className="text-sm text-[var(--text-main)]">{report.investigationResult}</p>
        </div>
      )}

      {/* 최종 판결 */}
      {report.verdict && (
        <div className="rounded-xl border border-amber-200 bg-amber-50 px-4 py-3">
          <p className="text-xs font-semibold text-amber-700 mb-1">최종 판결</p>
          <p className="text-sm text-amber-900">{report.verdict}</p>
        </div>
      )}
    </div>
  );
}

function ReportListItem({ report, defaultExpanded = false }: { report: AutopsyReport; defaultExpanded?: boolean }) {
  const [expanded, setExpanded] = useState(defaultExpanded);

  return (
    <div className="rounded-2xl border border-[var(--line)] bg-white shadow-sm overflow-hidden">
      <button
        onClick={() => setExpanded(!expanded)}
        className="w-full flex items-center justify-between px-5 py-4 text-left hover:bg-[var(--sidebar-surface)]"
      >
        <div className="flex items-center gap-3">
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-[#edf2ff]">
            <FileSearch className="h-4 w-4 text-[var(--brand)]" strokeWidth={1.8} />
          </div>
          <div>
            <p className="font-bold text-[var(--text-main)]">
              {report.targetYear}년 {report.targetMonth}월 소비 부검
            </p>
            <p className="text-xs text-[var(--text-sub)]">
              총 {formatCurrency(report.totalSpent)} · {report.transactionCount}건
            </p>
          </div>
        </div>
        {expanded ? <ChevronUp className="h-4 w-4 text-[var(--text-sub)]" /> : <ChevronDown className="h-4 w-4 text-[var(--text-sub)]" />}
      </button>

      {expanded && (
        <div className="border-t border-[var(--line)] px-5 py-4">
          <ReportDetail report={report} />
        </div>
      )}
    </div>
  );
}

export default function AutopsyPage() {
  const [selectedMonth, setSelectedMonth] = useState(getCurrentYearMonth());
  const { data: list, isLoading: listLoading } = useAutopsyList();
  const createAutopsy = useCreateAutopsy();

  const handleCreate = () => {
    createAutopsy.mutate(selectedMonth, {
      onError: (err: unknown) => {
        const msg =
          (err as { response?: { data?: { error?: { message?: string } } } })
            ?.response?.data?.error?.message ?? '리포트 생성에 실패했습니다.';
        alert(msg);
      },
    });
  };

  return (
    <div className="space-y-5">
      {/* 헤더 */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-xl font-bold text-[var(--text-main)]">소비 부검 리포트</h1>
          <p className="text-sm text-[var(--text-sub)]">월간 소비를 포렌식 스타일로 분석합니다.</p>
        </div>
        <div className="flex items-center gap-2">
          <MonthPicker value={selectedMonth} onChange={setSelectedMonth} />
          <button
            onClick={handleCreate}
            disabled={createAutopsy.isPending}
            className="flex items-center gap-2 rounded-xl bg-[var(--brand)] px-4 py-2 text-sm font-semibold text-white hover:opacity-90 disabled:opacity-50"
          >
            <FileSearch className={`h-4 w-4 ${createAutopsy.isPending ? 'animate-spin' : ''}`} strokeWidth={1.8} />
            {createAutopsy.isPending ? '분석 중...' : '부검 시작'}
          </button>
        </div>
      </div>

      {/* 리포트 목록 */}
      {listLoading ? (
        <div className="space-y-3">
          {Array.from({ length: 3 }).map((_, i) => (
            <div key={i} className="h-20 animate-pulse rounded-2xl bg-[var(--sidebar-surface)]" />
          ))}
        </div>
      ) : list && list.length > 0 ? (
        <div className="space-y-3">
          {list.map((report, idx) => (
            <ReportListItem key={report.id} report={report} defaultExpanded={idx === 0} />
          ))}
        </div>
      ) : (
        <div className="rounded-2xl border border-[var(--line)] bg-white px-5 py-12 text-center">
          <AlertCircle className="mx-auto mb-3 h-10 w-10 text-[var(--text-sub)]" strokeWidth={1.5} />
          <p className="text-sm text-[var(--text-sub)]">아직 생성된 부검 리포트가 없습니다.</p>
          <p className="mt-1 text-xs text-[var(--text-sub)]">월을 선택한 뒤 '부검 시작' 버튼을 눌러주세요.</p>
        </div>
      )}
    </div>
  );
}
