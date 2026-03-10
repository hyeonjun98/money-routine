package com.ssafy.moneyroutine.domain.autopsy.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.moneyroutine.domain.autopsy.dto.response.AutopsyResponseDto;
import com.ssafy.moneyroutine.domain.autopsy.entity.AutopsyReport;
import com.ssafy.moneyroutine.domain.autopsy.entity.AutopsyStatus;
import com.ssafy.moneyroutine.domain.autopsy.repository.AutopsyReportRepository;
import com.ssafy.moneyroutine.domain.member.entity.Member;
import com.ssafy.moneyroutine.domain.member.repository.MemberRepository;
import com.ssafy.moneyroutine.domain.transaction.entity.Transaction;
import com.ssafy.moneyroutine.domain.transaction.repository.TransactionRepository;
import com.ssafy.moneyroutine.global.error.ErrorCode;
import com.ssafy.moneyroutine.global.error.exception.BusinessException;
import com.ssafy.moneyroutine.global.gms.GmsApiClient;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AutopsyService {

    private final MemberRepository memberRepository;
    private final TransactionRepository transactionRepository;
    private final AutopsyReportRepository autopsyReportRepository;
    private final GmsApiClient gmsApiClient;
    private final ObjectMapper objectMapper;

    private static final Map<String, String> CATEGORY_NAMES = Map.of(
            "CG-9ca85f66311a23d", "생활",
            "CG-4fa85f6455cad4a", "교통",
            "CG-4fa85f6425ad1d3", "대형마트",
            "CG-3fa85f6425e811e", "주유",
            "CG-7fa85f6425bc311", "통신",
            "CG-8fa85f6425e1123", "해외",
            "CG-6dd85f6425ez11o", "교육/육아"
    );

    /**
     * 소비 부검 리포트 생성
     */
    @Transactional
    public AutopsyResponseDto autopsy(Long memberId, int year, int month) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_MEMBER));

        // 이미 동일 월 리포트가 있으면 반환
        autopsyReportRepository.findByMemberIdAndTargetYearAndTargetMonth(memberId, year, month)
                .ifPresent(existing -> {
                    throw new BusinessException(ErrorCode.DUPLICATE_RESOURCE);
                });

        List<Transaction> transactions = transactionRepository.findByMemberIdAndYearMonth(memberId, year, month);

        log.debug("소비 부검 시작: memberId={}, {}년 {}월, 거래{}건", memberId, year, month, transactions.size());

        if (transactions.isEmpty()) {
            throw new BusinessException(ErrorCode.NOT_FOUND_RESOURCE);
        }

        // 전월 데이터
        LocalDate prevMonth = LocalDate.of(year, month, 1).minusMonths(1);
        List<Transaction> prevTransactions = transactionRepository.findByMemberIdAndYearMonth(
                memberId, prevMonth.getYear(), prevMonth.getMonthValue());

        long totalSpent = transactions.stream().mapToLong(Transaction::getAmount).sum();
        long prevMonthSpent = prevTransactions.stream().mapToLong(Transaction::getAmount).sum();

        // 분석 데이터 구성
        String suspectProfiles = buildSuspectProfiles(transactions, totalSpent);
        String timelineData = buildTimelineData(transactions);
        String evidenceAnalysis = buildEvidenceAnalysis(transactions, totalSpent);

        AutopsyReport report = autopsyReportRepository.save(
                AutopsyReport.builder()
                        .member(member)
                        .status(AutopsyStatus.PROCESSING)
                        .targetYear(year)
                        .targetMonth(month)
                        .totalSpent(totalSpent)
                        .transactionCount(transactions.size())
                        .prevMonthSpent(prevMonthSpent > 0 ? prevMonthSpent : null)
                        .suspectProfiles(suspectProfiles)
                        .timelineData(timelineData)
                        .evidenceAnalysis(evidenceAnalysis)
                        .build());

        // GMS Gemini 연동 — 집계 데이터 기반 LLM 부검 분석
        String caseSummary, investigationResult, verdict;
        try {
            String prompt = buildAutopsyPrompt(transactions, totalSpent, prevMonthSpent,
                    suspectProfiles, evidenceAnalysis, year, month);
            Map<String, Object> llmResult = gmsApiClient.callJson(prompt);
            caseSummary = (String) llmResult.getOrDefault("caseSummary",
                    buildCaseSummaryFallback(transactions, totalSpent, prevMonthSpent, year, month));
            investigationResult = (String) llmResult.getOrDefault("investigationResult",
                    buildInvestigationResultFallback(transactions, totalSpent));
            verdict = (String) llmResult.getOrDefault("verdict",
                    buildVerdictFallback(transactions, totalSpent, prevMonthSpent));
        } catch (Exception e) {
            log.warn("LLM 부검 분석 실패, 룰 기반으로 대체: {}", e.getMessage());
            caseSummary = buildCaseSummaryFallback(transactions, totalSpent, prevMonthSpent, year, month);
            investigationResult = buildInvestigationResultFallback(transactions, totalSpent);
            verdict = buildVerdictFallback(transactions, totalSpent, prevMonthSpent);
        }

        report.complete(caseSummary, investigationResult, verdict);

        log.debug("소비 부검 완료: memberId={}, {}년 {}월, 총{}원", memberId, year, month, totalSpent);

        return AutopsyResponseDto.from(report);
    }

    /**
     * 특정 월 리포트 조회
     */
    @Transactional(readOnly = true)
    public AutopsyResponseDto getReport(Long memberId, int year, int month) {
        AutopsyReport report = autopsyReportRepository
                .findByMemberIdAndTargetYearAndTargetMonth(memberId, year, month)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_RESOURCE));
        return AutopsyResponseDto.from(report);
    }

    /**
     * 부검 리포트 목록 조회
     */
    @Transactional(readOnly = true)
    public List<AutopsyResponseDto> getList(Long memberId) {
        return autopsyReportRepository.findAllByMemberIdOrderByCreatedAtDesc(memberId)
                .stream()
                .map(AutopsyResponseDto::from)
                .collect(Collectors.toList());
    }

    // ---- 분석 데이터 빌더 ----

    /**
     * 용의자 프로파일: 카테고리별 지출 비중
     */
    private String buildSuspectProfiles(List<Transaction> transactions, long totalSpent) {
        Map<String, Long> categoryAmounts = new LinkedHashMap<>();
        for (Transaction t : transactions) {
            String catId = t.getCategoryId() != null ? t.getCategoryId() : "기타";
            categoryAmounts.merge(catId, t.getAmount(), Long::sum);
        }

        List<Map<String, Object>> profiles = categoryAmounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .map(entry -> {
                    Map<String, Object> profile = new LinkedHashMap<>();
                    profile.put("categoryId", entry.getKey());
                    profile.put("categoryName", CATEGORY_NAMES.getOrDefault(entry.getKey(), "기타"));
                    profile.put("amount", entry.getValue());
                    profile.put("percent", Math.round((double) entry.getValue() / totalSpent * 1000) / 10.0);
                    profile.put("count", transactions.stream()
                            .filter(t -> entry.getKey().equals(t.getCategoryId() != null ? t.getCategoryId() : "기타"))
                            .count());
                    return profile;
                })
                .collect(Collectors.toList());

        return toJson(profiles);
    }

    /**
     * 타임라인: 일별 지출 추이
     */
    private String buildTimelineData(List<Transaction> transactions) {
        Map<LocalDate, Long> dailyTotals = new LinkedHashMap<>();
        for (Transaction t : transactions) {
            dailyTotals.merge(t.getTransactionDate(), t.getAmount(), Long::sum);
        }

        List<Map<String, Object>> timeline = dailyTotals.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> {
                    Map<String, Object> day = new LinkedHashMap<>();
                    day.put("date", entry.getKey().toString());
                    day.put("amount", entry.getValue());
                    day.put("count", transactions.stream()
                            .filter(t -> t.getTransactionDate().equals(entry.getKey()))
                            .count());
                    return day;
                })
                .collect(Collectors.toList());

        return toJson(timeline);
    }

    /**
     * 증거 분석: 시간대별 패턴, 평일/주말 비교, TOP 지출
     */
    private String buildEvidenceAnalysis(List<Transaction> transactions, long totalSpent) {
        // 시간대별 분류
        Map<String, Long> timeSlots = new LinkedHashMap<>();
        timeSlots.put("새벽(00-06)", 0L);
        timeSlots.put("오전(06-12)", 0L);
        timeSlots.put("오후(12-18)", 0L);
        timeSlots.put("저녁(18-22)", 0L);
        timeSlots.put("심야(22-24)", 0L);

        for (Transaction t : transactions) {
            if (t.getTransactionTime() == null) continue;
            int hour = t.getTransactionTime().getHour();
            if (hour < 6) timeSlots.merge("새벽(00-06)", t.getAmount(), Long::sum);
            else if (hour < 12) timeSlots.merge("오전(06-12)", t.getAmount(), Long::sum);
            else if (hour < 18) timeSlots.merge("오후(12-18)", t.getAmount(), Long::sum);
            else if (hour < 22) timeSlots.merge("저녁(18-22)", t.getAmount(), Long::sum);
            else timeSlots.merge("심야(22-24)", t.getAmount(), Long::sum);
        }

        // 평일/주말
        long weekdayAmount = transactions.stream()
                .filter(t -> {
                    DayOfWeek d = t.getTransactionDate().getDayOfWeek();
                    return d != DayOfWeek.SATURDAY && d != DayOfWeek.SUNDAY;
                }).mapToLong(Transaction::getAmount).sum();
        long weekendAmount = totalSpent - weekdayAmount;

        // TOP 5 단건 지출
        List<Map<String, Object>> topSpending = transactions.stream()
                .sorted(Comparator.comparingLong(Transaction::getAmount).reversed())
                .limit(5)
                .map(t -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("merchant", t.getMerchantName());
                    item.put("amount", t.getAmount());
                    item.put("date", t.getTransactionDate().toString());
                    item.put("category", t.getCategoryId() != null
                            ? CATEGORY_NAMES.getOrDefault(t.getCategoryId(), "기타") : "기타");
                    return item;
                })
                .collect(Collectors.toList());

        Map<String, Object> analysis = new LinkedHashMap<>();
        analysis.put("timeSlots", timeSlots);
        analysis.put("weekdayAmount", weekdayAmount);
        analysis.put("weekendAmount", weekendAmount);
        analysis.put("topSpending", topSpending);

        return toJson(analysis);
    }

    // ---- GMS 프롬프트 빌더 ----

    private String buildAutopsyPrompt(List<Transaction> transactions, long totalSpent,
                                      long prevMonthSpent, String suspectProfiles,
                                      String evidenceAnalysis, int year, int month) {
        String changeRateStr = "";
        if (prevMonthSpent > 0) {
            double rate = (double) (totalSpent - prevMonthSpent) / prevMonthSpent * 100;
            changeRateStr = String.format("%.1f%% %s", Math.abs(rate), rate >= 0 ? "증가" : "감소");
        }

        StringBuilder sb = new StringBuilder();
        sb.append("당신은 소비 패턴을 포렌식 스타일로 분석하는 전문가입니다.\n");
        sb.append(String.format("%d년 %d월의 소비 부검 데이터를 분석하고 통찰력 있는 리포트를 작성해주세요.\n\n", year, month));
        sb.append(String.format("총 지출: %,d원 (%d건)\n", totalSpent, transactions.size()));
        if (prevMonthSpent > 0) {
            sb.append(String.format("전월 지출: %,d원 (전월 대비 %s)\n\n", prevMonthSpent, changeRateStr));
        }
        sb.append("카테고리별 지출 (용의자 프로파일):\n").append(suspectProfiles).append("\n\n");
        sb.append("시간대·TOP 5 지출 (핵심 증거):\n").append(evidenceAnalysis).append("\n\n");
        sb.append("반드시 아래 JSON 형식으로만 응답하세요. 다른 텍스트 없이 JSON만 반환하세요.\n");
        sb.append("{\n");
        sb.append("  \"caseSummary\": \"사건 개요 (2~3문장, 핵심 수치 포함, 한국어)\",\n");
        sb.append("  \"investigationResult\": \"수사 소견 (3~4문장, 주요 특징과 위험 신호 분석, 한국어)\",\n");
        sb.append("  \"verdict\": \"최종 판결 및 개선 방향 (2~3문장, 구체적 행동 제안 포함, 한국어)\"\n");
        sb.append("}");
        return sb.toString();
    }

    // ---- 룰 기반 폴백 (LLM 실패 시) ----

    private String buildCaseSummaryFallback(List<Transaction> transactions, long totalSpent,
                                    long prevMonthSpent, int year, int month) {
        String trend = "";
        if (prevMonthSpent > 0) {
            double change = (double) (totalSpent - prevMonthSpent) / prevMonthSpent * 100;
            trend = change >= 0
                    ? String.format(" 전월 대비 %.1f%% 증가했습니다.", change)
                    : String.format(" 전월 대비 %.1f%% 감소했습니다.", Math.abs(change));
        }

        // 최다 지출 카테고리
        Map<String, Long> catAmounts = new HashMap<>();
        for (Transaction t : transactions) {
            String cat = t.getCategoryId() != null ? t.getCategoryId() : "기타";
            catAmounts.merge(cat, t.getAmount(), Long::sum);
        }
        String topCat = catAmounts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(e -> CATEGORY_NAMES.getOrDefault(e.getKey(), "기타"))
                .orElse("기타");

        return String.format("%d년 %d월 총 %,d원 지출, 전체 %d건 결제.%s 주요 지출 카테고리는 '%s'입니다.",
                year, month, totalSpent, transactions.size(), trend, topCat);
    }

    private String buildInvestigationResultFallback(List<Transaction> transactions, long totalSpent) {
        List<String> findings = new ArrayList<>();

        long lateNightAmount = transactions.stream()
                .filter(t -> t.getTransactionTime() != null)
                .filter(t -> t.getTransactionTime().getHour() >= 22 || t.getTransactionTime().getHour() < 6)
                .mapToLong(Transaction::getAmount).sum();

        if (lateNightAmount > 0) {
            double ratio = (double) lateNightAmount / totalSpent * 100;
            findings.add(String.format("심야 시간대 지출: %,d원 (%.1f%%)", lateNightAmount, ratio));
        }

        long weekendAmount = transactions.stream()
                .filter(t -> {
                    DayOfWeek d = t.getTransactionDate().getDayOfWeek();
                    return d == DayOfWeek.SATURDAY || d == DayOfWeek.SUNDAY;
                }).mapToLong(Transaction::getAmount).sum();

        if (weekendAmount > 0) {
            double ratio = (double) weekendAmount / totalSpent * 100;
            findings.add(String.format("주말 지출: %,d원 (%.1f%%)", weekendAmount, ratio));
        }

        long smallCount = transactions.stream().filter(t -> t.getAmount() <= 10_000).count();
        if (smallCount > 0) {
            findings.add(String.format("소액(1만원 이하) 결제: %d건", smallCount));
        }

        if (findings.isEmpty()) return "이 달의 특이사항이 없습니다.";
        return String.join(" | ", findings);
    }

    private String buildVerdictFallback(List<Transaction> transactions, long totalSpent, long prevMonthSpent) {
        if (prevMonthSpent <= 0) return "전월 데이터가 없어 비교 평가가 어렵습니다. 꾸준한 지출 기록을 유지하세요.";

        double changeRate = (double) (totalSpent - prevMonthSpent) / prevMonthSpent * 100;
        long avgAmount = totalSpent / Math.max(1, transactions.size());

        if (changeRate > 20) return String.format("이번 달 지출이 전월 대비 %.1f%% 급증했습니다. 지출 항목을 점검해 보세요.", changeRate);
        if (changeRate < -10) return String.format("이번 달 지출이 전월 대비 %.1f%% 감소했습니다. 잘 절약하고 있습니다!", Math.abs(changeRate));
        if (avgAmount > 50_000) return "건당 평균 지출이 높습니다. 고액 지출을 중심으로 필요 여부를 검토하세요.";
        return "이번 달 소비 패턴은 비교적 안정적입니다.";
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return "{}";
        }
    }
}
