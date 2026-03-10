package com.ssafy.moneyroutine.domain.diagnosis.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.moneyroutine.domain.diagnosis.dto.response.DiagnosisPatternDto;
import com.ssafy.moneyroutine.domain.diagnosis.dto.response.DiagnosisResponseDto;
import com.ssafy.moneyroutine.domain.diagnosis.entity.DiagnosisPattern;
import com.ssafy.moneyroutine.domain.diagnosis.entity.DiagnosisResult;
import com.ssafy.moneyroutine.domain.diagnosis.entity.DiagnosisStatus;
import com.ssafy.moneyroutine.domain.diagnosis.repository.DiagnosisPatternRepository;
import com.ssafy.moneyroutine.domain.diagnosis.repository.DiagnosisResultRepository;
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
import java.util.HashMap;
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
public class DiagnosisService {

    private final MemberRepository memberRepository;
    private final TransactionRepository transactionRepository;
    private final DiagnosisResultRepository diagnosisResultRepository;
    private final DiagnosisPatternRepository diagnosisPatternRepository;
    private final GmsApiClient gmsApiClient;
    private final ObjectMapper objectMapper;

    /**
     * 소비 체질 진단 실행 — 전체 기간 거래내역 분석 후 LLM 결과 저장
     */
    @Transactional
    public DiagnosisResponseDto diagnose(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_MEMBER));

        // 최근 6개월 거래내역 분석
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusMonths(6);

        List<Transaction> transactions = transactionRepository
                .findAllByMemberIdAndTransactionDateBetweenOrderByTransactionDateDescTransactionTimeDesc(
                        memberId, startDate, endDate);

        log.debug("체질 진단 시작: memberId={}, 거래{}건", memberId, transactions.size());

        if (transactions.isEmpty()) {
            throw new BusinessException(ErrorCode.NOT_FOUND_RESOURCE);
        }

        // DiagnosisResult 생성 (PROCESSING)
        DiagnosisResult result = diagnosisResultRepository.save(
                DiagnosisResult.builder()
                        .member(member)
                        .status(DiagnosisStatus.PROCESSING)
                        .dataPeriodStart(startDate)
                        .dataPeriodEnd(endDate)
                        .transactionCount(transactions.size())
                        .build());

        // 패턴 분석
        List<DetectedPattern> patterns = detectPatterns(transactions);

        // DiagnosisPattern 저장
        List<DiagnosisPattern> savedPatterns = new ArrayList<>();
        for (DetectedPattern p : patterns) {
            savedPatterns.add(diagnosisPatternRepository.save(
                    DiagnosisPattern.builder()
                            .diagnosisResult(result)
                            .patternType(p.type)
                            .patternName(p.name)
                            .description(p.description)
                            .evidenceData(p.evidenceJson)
                            .severity(p.severity)
                            .build()));
        }

        // GMS Gemini 연동 — 패턴 데이터 기반 LLM 분석
        String typeName, typeDescription, analysisSummary, suggestions;
        try {
            String prompt = buildDiagnosisPrompt(transactions, patterns, startDate, endDate);
            Map<String, Object> llmResult = gmsApiClient.callJson(prompt);
            typeName = (String) llmResult.getOrDefault("typeName", deriveTypeNameFallback(patterns));
            typeDescription = (String) llmResult.getOrDefault("typeDescription", deriveTypeDescriptionFallback(patterns));
            analysisSummary = (String) llmResult.getOrDefault("analysisSummary", buildAnalysisSummaryFallback(transactions, patterns));
            Object suggestionsRaw = llmResult.get("suggestions");
            suggestions = objectMapper.writeValueAsString(
                    suggestionsRaw != null ? suggestionsRaw : buildSuggestionsFallback(patterns));
        } catch (Exception e) {
            log.warn("LLM 분석 실패, 룰 기반으로 대체: {}", e.getMessage());
            typeName = deriveTypeNameFallback(patterns);
            typeDescription = deriveTypeDescriptionFallback(patterns);
            analysisSummary = buildAnalysisSummaryFallback(transactions, patterns);
            suggestions = buildSuggestionsFallback(patterns);
        }

        result.complete(typeName, typeDescription, analysisSummary, suggestions);

        log.debug("체질 진단 완료: memberId={}, type={}", memberId, typeName);

        List<DiagnosisPatternDto> patternDtos = savedPatterns.stream()
                .map(DiagnosisPatternDto::from)
                .collect(Collectors.toList());

        return DiagnosisResponseDto.from(result, patternDtos);
    }

    /**
     * 최신 진단 결과 조회
     */
    @Transactional(readOnly = true)
    public DiagnosisResponseDto getLatest(Long memberId) {
        DiagnosisResult result = diagnosisResultRepository
                .findTopByMemberIdOrderByCreatedAtDesc(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_RESOURCE));

        List<DiagnosisPatternDto> patterns = diagnosisPatternRepository
                .findAllByDiagnosisResultId(result.getId())
                .stream().map(DiagnosisPatternDto::from).collect(Collectors.toList());

        return DiagnosisResponseDto.from(result, patterns);
    }

    /**
     * 진단 이력 목록 조회
     */
    @Transactional(readOnly = true)
    public List<DiagnosisResponseDto> getHistory(Long memberId) {
        return diagnosisResultRepository
                .findAllByMemberIdOrderByCreatedAtDesc(memberId)
                .stream()
                .map(r -> {
                    List<DiagnosisPatternDto> patterns = diagnosisPatternRepository
                            .findAllByDiagnosisResultId(r.getId())
                            .stream().map(DiagnosisPatternDto::from).collect(Collectors.toList());
                    return DiagnosisResponseDto.from(r, patterns);
                })
                .collect(Collectors.toList());
    }

    // ---- 패턴 감지 로직 ----

    private List<DetectedPattern> detectPatterns(List<Transaction> transactions) {
        List<DetectedPattern> patterns = new ArrayList<>();

        patterns.addAll(detectTimePatterns(transactions));
        patterns.addAll(detectCategoryPatterns(transactions));
        patterns.addAll(detectAmountPatterns(transactions));

        return patterns;
    }

    private List<DetectedPattern> detectTimePatterns(List<Transaction> transactions) {
        List<DetectedPattern> patterns = new ArrayList<>();
        long total = transactions.size();

        // 심야 소비 (22~04시)
        long lateNight = transactions.stream()
                .filter(t -> t.getTransactionTime() != null)
                .filter(t -> {
                    int hour = t.getTransactionTime().getHour();
                    return hour >= 22 || hour <= 4;
                }).count();

        if (total > 0 && (double) lateNight / total >= 0.15) {
            double ratio = Math.round((double) lateNight / total * 1000) / 10.0;
            Map<String, Object> evidence = new HashMap<>();
            evidence.put("lateNightCount", lateNight);
            evidence.put("totalCount", total);
            evidence.put("ratio", ratio);

            patterns.add(new DetectedPattern(
                    "TIME", "심야 충동 소비",
                    String.format("전체 결제의 %.1f%%가 심야(22시~04시)에 발생합니다.", ratio),
                    toJson(evidence),
                    ratio >= 0.25 ? "HIGH" : "MEDIUM"));
        }

        // 주말 과소비
        long weekdayCount = transactions.stream()
                .filter(t -> {
                    DayOfWeek dow = t.getTransactionDate().getDayOfWeek();
                    return dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY;
                }).count();
        long weekendCount = total - weekdayCount;

        long weekdayAmount = transactions.stream()
                .filter(t -> {
                    DayOfWeek dow = t.getTransactionDate().getDayOfWeek();
                    return dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY;
                }).mapToLong(Transaction::getAmount).sum();
        long weekendAmount = transactions.stream()
                .filter(t -> {
                    DayOfWeek dow = t.getTransactionDate().getDayOfWeek();
                    return dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY;
                }).mapToLong(Transaction::getAmount).sum();

        if (weekdayCount > 0 && weekendCount > 0) {
            double weekdayAvg = (double) weekdayAmount / weekdayCount;
            double weekendAvg = (double) weekendAmount / weekendCount;
            if (weekendAvg >= weekdayAvg * 1.8) {
                double ratio = Math.round(weekendAvg / weekdayAvg * 10) / 10.0;
                Map<String, Object> evidence = new HashMap<>();
                evidence.put("weekdayAvg", (long) weekdayAvg);
                evidence.put("weekendAvg", (long) weekendAvg);
                evidence.put("ratio", ratio);

                patterns.add(new DetectedPattern(
                        "TIME", "주말 과소비",
                        String.format("주말 평균 지출이 평일의 %.1f배입니다.", ratio),
                        toJson(evidence),
                        ratio >= 2.5 ? "HIGH" : "MEDIUM"));
            }
        }

        return patterns;
    }

    private List<DetectedPattern> detectCategoryPatterns(List<Transaction> transactions) {
        List<DetectedPattern> patterns = new ArrayList<>();

        long totalAmount = transactions.stream().mapToLong(Transaction::getAmount).sum();
        if (totalAmount == 0) return patterns;

        // 카테고리별 집계
        Map<String, Long> categoryAmounts = new HashMap<>();
        Map<String, String> categoryNames = Map.of(
                "CG-9ca85f66311a23d", "생활",
                "CG-4fa85f6455cad4a", "교통",
                "CG-4fa85f6425ad1d3", "대형마트",
                "CG-3fa85f6425e811e", "주유",
                "CG-7fa85f6425bc311", "통신",
                "CG-8fa85f6425e1123", "해외",
                "CG-6dd85f6425ez11o", "교육/육아"
        );

        for (Transaction t : transactions) {
            String catId = t.getCategoryId() != null ? t.getCategoryId() : "기타";
            categoryAmounts.merge(catId, t.getAmount(), Long::sum);
        }

        // 특정 카테고리 편중 감지 (40% 이상)
        for (Map.Entry<String, Long> entry : categoryAmounts.entrySet()) {
            double ratio = (double) entry.getValue() / totalAmount;
            if (ratio >= 0.40) {
                String catName = categoryNames.getOrDefault(entry.getKey(), "기타");
                double pct = Math.round(ratio * 1000) / 10.0;
                Map<String, Object> evidence = new HashMap<>();
                evidence.put("categoryName", catName);
                evidence.put("amount", entry.getValue());
                evidence.put("percent", pct);

                patterns.add(new DetectedPattern(
                        "CATEGORY", catName + " 편중 소비",
                        String.format("전체 지출의 %.1f%%가 '%s' 카테고리에 집중되어 있습니다.", pct, catName),
                        toJson(evidence),
                        ratio >= 0.55 ? "HIGH" : "MEDIUM"));
            }
        }

        return patterns;
    }

    private List<DetectedPattern> detectAmountPatterns(List<Transaction> transactions) {
        List<DetectedPattern> patterns = new ArrayList<>();

        // 소액 다빈도 (1만원 이하, 월 20건 이상)
        long months = Math.max(1, java.time.temporal.ChronoUnit.MONTHS.between(
                transactions.stream().map(Transaction::getTransactionDate).min(java.util.Comparator.naturalOrder()).orElse(LocalDate.now()),
                LocalDate.now()) + 1);

        long smallCount = transactions.stream()
                .filter(t -> t.getAmount() <= 10_000).count();
        double smallPerMonth = (double) smallCount / months;

        if (smallPerMonth >= 20) {
            Map<String, Object> evidence = new HashMap<>();
            evidence.put("totalSmallCount", smallCount);
            evidence.put("avgPerMonth", Math.round(smallPerMonth * 10) / 10.0);

            patterns.add(new DetectedPattern(
                    "FREQUENCY", "소액 다빈도 소비",
                    String.format("월 평균 %.0f건의 소액(1만원 이하) 결제가 발생합니다.", smallPerMonth),
                    toJson(evidence),
                    smallPerMonth >= 40 ? "HIGH" : "MEDIUM"));
        }

        // 고액 저빈도 (10만원 이상, 월 5건 이상)
        long largeCount = transactions.stream()
                .filter(t -> t.getAmount() >= 100_000).count();
        double largePerMonth = (double) largeCount / months;

        if (largePerMonth >= 5) {
            Map<String, Object> evidence = new HashMap<>();
            evidence.put("totalLargeCount", largeCount);
            evidence.put("avgPerMonth", Math.round(largePerMonth * 10) / 10.0);

            patterns.add(new DetectedPattern(
                    "AMOUNT", "고액 저빈도 소비",
                    String.format("월 평균 %.0f건의 고액(10만원 이상) 결제가 발생합니다.", largePerMonth),
                    toJson(evidence),
                    largePerMonth >= 10 ? "HIGH" : "MEDIUM"));
        }

        return patterns;
    }

    // ---- GMS 프롬프트 빌더 ----

    private String buildDiagnosisPrompt(List<Transaction> transactions, List<DetectedPattern> patterns,
                                        LocalDate startDate, LocalDate endDate) {
        long totalAmount = transactions.stream().mapToLong(Transaction::getAmount).sum();

        StringBuilder sb = new StringBuilder();
        sb.append("당신은 소비 데이터 분석 전문가입니다. 사용자의 소비 체질을 친절하고 통찰력 있게 진단해주세요.\n\n");
        sb.append(String.format("분석 기간: %s ~ %s\n", startDate, endDate));
        sb.append(String.format("총 거래 건수: %d건\n", transactions.size()));
        sb.append(String.format("총 지출 금액: %,d원\n\n", totalAmount));

        sb.append("감지된 소비 패턴:\n");
        if (patterns.isEmpty()) {
            sb.append("- 특이 패턴 없음\n");
        } else {
            for (DetectedPattern p : patterns) {
                sb.append(String.format("- [%s] %s (위험도: %s): %s\n",
                        p.type, p.name, p.severity, p.description));
            }
        }

        sb.append("\n위 분석을 바탕으로 반드시 아래 JSON 형식으로만 응답하세요. 다른 텍스트 없이 JSON만 반환하세요.\n");
        sb.append("{\n");
        sb.append("  \"typeName\": \"소비 유형명 (예: 심야 충동 소비형, 15자 이내, 한국어)\",\n");
        sb.append("  \"typeDescription\": \"유형 설명 (2~3문장, 사용자 친화적인 한국어)\",\n");
        sb.append("  \"analysisSummary\": \"전체 분석 요약 (3~4문장, 구체적인 수치 포함, 한국어)\",\n");
        sb.append("  \"suggestions\": [\"개선 제안1\", \"개선 제안2\", \"개선 제안3\"]\n");
        sb.append("}");

        return sb.toString();
    }

    // ---- 룰 기반 폴백 (LLM 실패 시) ----

    private String deriveTypeNameFallback(List<DetectedPattern> patterns) {
        boolean hasLateNight = patterns.stream().anyMatch(p -> p.name.contains("심야"));
        boolean hasSmall = patterns.stream().anyMatch(p -> p.name.contains("소액"));
        boolean hasBig = patterns.stream().anyMatch(p -> p.name.contains("고액"));
        boolean hasWeekend = patterns.stream().anyMatch(p -> p.name.contains("주말"));

        if (hasLateNight) return "심야 충동 소비형";
        if (hasSmall) return "소확행 중독형";
        if (hasBig && hasWeekend) return "주말 플렉스형";
        if (hasBig) return "고액 집중 소비형";
        return "균형 소비형";
    }

    private String deriveTypeDescriptionFallback(List<DetectedPattern> patterns) {
        if (patterns.isEmpty()) return "특별한 소비 패턴이 감지되지 않았습니다.";
        return patterns.get(0).description;
    }

    private String buildAnalysisSummaryFallback(List<Transaction> transactions, List<DetectedPattern> patterns) {
        long totalAmount = transactions.stream().mapToLong(Transaction::getAmount).sum();
        return String.format("분석 기간 총 %d건, 총 %,d원 지출. 주요 패턴 %d개 감지.",
                transactions.size(), totalAmount, patterns.size());
    }

    private String buildSuggestionsFallback(List<DetectedPattern> patterns) {
        List<String> suggestions = new ArrayList<>();
        for (DetectedPattern p : patterns) {
            if (p.name.contains("심야")) suggestions.add("심야 시간대 결제 전 '24시간 룰' 적용하기");
            if (p.name.contains("소액")) suggestions.add("커피·편의점 소비 주간 예산 설정하기");
            if (p.name.contains("주말")) suggestions.add("주말 외출 전 예산 한도 정하기");
            if (p.name.contains("고액")) suggestions.add("10만원 이상 결제 시 하루 고민 후 결정하기");
        }
        if (suggestions.isEmpty()) suggestions.add("현재 소비 패턴을 유지하세요.");
        try {
            return objectMapper.writeValueAsString(suggestions);
        } catch (Exception e) {
            return "[]";
        }
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return "{}";
        }
    }

    private static class DetectedPattern {
        String type, name, description, evidenceJson, severity;

        DetectedPattern(String type, String name, String description,
                        String evidenceJson, String severity) {
            this.type = type;
            this.name = name;
            this.description = description;
            this.evidenceJson = evidenceJson;
            this.severity = severity;
        }
    }
}
