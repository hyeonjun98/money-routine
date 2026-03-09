'use client';

import { useState } from 'react';
import { Microscope, Zap, ChevronDown, ChevronUp, Clock, RefreshCw } from 'lucide-react';
import { useDiagnosisLatest, useDiagnosisHistory, useDiagnose } from '@/app/hooks/useDiagnosis';
import type { DiagnosisResult, DiagnosisPattern } from '@/app/types/diagnosis';

const SEVERITY_COLOR: Record<string, string> = {
  HIGH: 'bg-red-50 border-red-200 text-red-700',
  MEDIUM: 'bg-yellow-50 border-yellow-200 text-yellow-700',
  LOW: 'bg-green-50 border-green-200 text-green-700',
};

const SEVERITY_LABEL: Record<string, string> = {
  HIGH: '높음',
  MEDIUM: '보통',
  LOW: '낮음',
};

function PatternCard({ pattern }: { pattern: DiagnosisPattern }) {
  return (
    <div className={`rounded-xl border p-4 ${SEVERITY_COLOR[pattern.severity] ?? 'bg-gray-50 border-gray-200'}`}>
      <div className="flex items-center justify-between mb-1">
        <span className="text-xs font-semibold uppercase tracking-wide opacity-70">{pattern.patternType}</span>
        <span className="rounded-full px-2 py-0.5 text-xs font-medium border">
          위험도 {SEVERITY_LABEL[pattern.severity] ?? pattern.severity}
        </span>
      </div>
      <p className="font-semibold text-sm">{pattern.patternName}</p>
      <p className="mt-1 text-xs leading-relaxed opacity-80">{pattern.description}</p>
    </div>
  );
}

function ResultCard({ result, isLatest = false }: { result: DiagnosisResult; isLatest?: boolean }) {
  const [expanded, setExpanded] = useState(isLatest);

  let suggestions: string[] = [];
  try {
    suggestions = JSON.parse(result.improvementSuggestions ?? '[]');
  } catch {
    suggestions = [];
  }

  return (
    <div className="rounded-2xl border border-[var(--line)] bg-white shadow-sm overflow-hidden">
      <button
        onClick={() => setExpanded(!expanded)}
        className="w-full flex items-center justify-between px-5 py-4 text-left hover:bg-[var(--sidebar-surface)]"
      >
        <div className="flex items-center gap-3">
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-[#edf2ff]">
            <Microscope className="h-4 w-4 text-[var(--brand)]" strokeWidth={1.8} />
          </div>
          <div>
            <p className="font-bold text-[var(--text-main)]">{result.typeName || '진단 중...'}</p>
            <p className="text-xs text-[var(--text-sub)] flex items-center gap-1 mt-0.5">
              <Clock className="h-3 w-3" />
              {result.dataPeriodStart} ~ {result.dataPeriodEnd} · {result.transactionCount}건 분석
            </p>
          </div>
        </div>
        {expanded ? <ChevronUp className="h-4 w-4 text-[var(--text-sub)]" /> : <ChevronDown className="h-4 w-4 text-[var(--text-sub)]" />}
      </button>

      {expanded && (
        <div className="border-t border-[var(--line)] px-5 py-4 space-y-4">
          {result.typeDescription && (
            <p className="text-sm text-[var(--text-sub)]">{result.typeDescription}</p>
          )}
          {result.analysisSummary && (
            <div className="rounded-xl bg-[var(--sidebar-surface)] px-4 py-3 text-sm text-[var(--text-main)]">
              {result.analysisSummary}
            </div>
          )}

          {result.patterns.length > 0 && (
            <div>
              <p className="mb-2 text-xs font-semibold text-[var(--text-sub)] uppercase tracking-wide">감지된 패턴</p>
              <div className="grid gap-2 sm:grid-cols-2">
                {result.patterns.map((p) => (
                  <PatternCard key={p.id} pattern={p} />
                ))}
              </div>
            </div>
          )}

          {suggestions.length > 0 && (
            <div>
              <p className="mb-2 text-xs font-semibold text-[var(--text-sub)] uppercase tracking-wide">개선 제안</p>
              <ul className="space-y-1.5">
                {suggestions.map((s, i) => (
                  <li key={i} className="flex items-start gap-2 text-sm text-[var(--text-main)]">
                    <Zap className="mt-0.5 h-3.5 w-3.5 shrink-0 text-[var(--brand)]" strokeWidth={1.8} />
                    {s}
                  </li>
                ))}
              </ul>
            </div>
          )}
        </div>
      )}
    </div>
  );
}

export default function DiagnosisPage() {
  const { data: latest, isLoading: latestLoading, isError: latestError } = useDiagnosisLatest();
  const { data: history } = useDiagnosisHistory();
  const diagnose = useDiagnose();

  const handleDiagnose = () => {
    diagnose.mutate(undefined, {
      onError: (err: unknown) => {
        const msg =
          (err as { response?: { data?: { error?: { message?: string } } } })
            ?.response?.data?.error?.message ?? '진단에 실패했습니다.';
        alert(msg);
      },
    });
  };

  return (
    <div className="space-y-5">
      {/* 헤더 */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-xl font-bold text-[var(--text-main)]">소비 체질 진단</h1>
          <p className="text-sm text-[var(--text-sub)]">최근 6개월 거래내역을 분석해 소비 유형을 파악합니다.</p>
        </div>
        <button
          onClick={handleDiagnose}
          disabled={diagnose.isPending}
          className="flex items-center gap-2 rounded-xl bg-[var(--brand)] px-4 py-2 text-sm font-semibold text-white hover:opacity-90 disabled:opacity-50"
        >
          <RefreshCw className={`h-4 w-4 ${diagnose.isPending ? 'animate-spin' : ''}`} strokeWidth={1.8} />
          {diagnose.isPending ? '분석 중...' : '새로 진단하기'}
        </button>
      </div>

      {/* 최신 결과 */}
      <div>
        <p className="mb-2 text-xs font-semibold text-[var(--text-sub)] uppercase tracking-wide">최신 진단 결과</p>
        {latestLoading ? (
          <div className="h-24 animate-pulse rounded-2xl bg-[var(--sidebar-surface)]" />
        ) : latestError ? (
          <div className="rounded-2xl border border-[var(--line)] bg-white px-5 py-8 text-center">
            <Microscope className="mx-auto mb-2 h-8 w-8 text-[var(--text-sub)]" strokeWidth={1.5} />
            <p className="text-sm text-[var(--text-sub)]">아직 진단 결과가 없습니다.</p>
            <p className="mt-1 text-xs text-[var(--text-sub)]">위의 버튼을 눌러 첫 진단을 시작해보세요.</p>
          </div>
        ) : latest ? (
          <ResultCard result={latest} isLatest />
        ) : null}
      </div>

      {/* 진단 이력 */}
      {history && history.length > 1 && (
        <div>
          <p className="mb-2 text-xs font-semibold text-[var(--text-sub)] uppercase tracking-wide">
            이전 진단 이력 ({history.length - 1}건)
          </p>
          <div className="space-y-3">
            {history.slice(1).map((r) => (
              <ResultCard key={r.id} result={r} />
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
