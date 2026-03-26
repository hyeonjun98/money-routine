package com.ssafy.moneyroutine.domain.chat.service.response;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.ssafy.moneyroutine.domain.chat.entity.ChatAnalysisResult;
import com.ssafy.moneyroutine.domain.chat.entity.ChatIntentType;
import com.ssafy.moneyroutine.domain.chat.entity.ChatPaymentContext;
import com.ssafy.moneyroutine.domain.chat.entity.ChatResponseStrategyInput;
import com.ssafy.moneyroutine.domain.chat.service.intent.ChatResponseStrategy;
import com.ssafy.moneyroutine.domain.chat.service.intent.ChatResponseTextFormatter;
import org.springframework.stereotype.Component;

@Component
public class AdviceIntentResponseStrategy implements ChatResponseStrategy {

    @Override
    public ChatIntentType supports() {
        return ChatIntentType.ADVICE;
    }

    @Override
    public String respond(ChatResponseStrategyInput input) {
        ChatPaymentContext context = input.context();
        ChatAnalysisResult analysis = input.context().analysis();
        List<ChatAnalysisResult.AnomalyPattern> anomalies = analysis.anomalies();
        List<ChatAnalysisResult.MonthlySpending> monthly = analysis.monthlyTotals();
        ChatAnalysisResult.PeriodComparison periodComparison = analysis.periodComparison();

        ChatAnalysisResult.CategorySpending topCategory = analysis.topCategory();
        String topCategoryName = topCategory == null ? "확인 필요" : topCategory.categoryName();

        double recentMonthChangePercent = calculateRecentMonthChangePercent(monthly, periodComparison);
        String periodText = ChatResponseTextFormatter.formatPeriodDescription(context.period().description());
        String diagnosis = String.format(
                "진단: %s 총지출은 %,d원이고 최근 월 지출은 전월 대비 %+,.1f%%입니다. 주원인 카테고리는 '%s'입니다.",
                periodText,
                analysis.totalPaymentAmount(),
                recentMonthChangePercent,
                topCategoryName
        );

        String monthlyLines = monthly.isEmpty()
                ? "기간별 월 집계가 없습니다."
                : ChatResponseTextFormatter.formatMonthlyLines(monthly, Math.max(1, monthly.size()));
        String evidence1 = String.format("근거1: 기간별 금액은 %s 입니다.", monthlyLines);

        String evidence2 = buildPeriodComparisonEvidence(monthly, anomalies, periodComparison);

        MerchantContribution topMerchant = findTopMerchantContribution(
                context.transactions(),
                analysis.totalPaymentAmount()
        );
        String evidence3 = buildContributionEvidence(topCategory, topMerchant);

        List<String> actions = new ArrayList<>();
        if (topCategory != null) {
            long categoryCap = recommendCategoryCap(topCategory.amount());
            actions.add(String.format(
                    "행동1: 다음 달 '%s' 카테고리 한도를 %,d원으로 설정해 지출 상한을 먼저 고정해보세요.",
                    topCategory.categoryName(),
                    categoryCap
            ));
        } else {
            actions.add("행동1: 다음 달 상위 지출 항목 1개에 우선 한도를 설정해 예산 통제를 시작해보세요.");
        }
        actions.add("행동2: 주 1회 같은 요일에 지출 상위 3건을 점검하고, 원인 메모를 남겨 재발 패턴을 줄여보세요.");
        if (containsType(anomalies, "SINGLE_OUTLIER")) {
            actions.add("행동3: 10만원 이상 결제는 알림 후 24시간 보류 규칙을 적용해 단건 급증을 줄여보세요.");
        } else {
            actions.add("행동3: 자주 발생하는 가맹점은 자동 분류 규칙을 적용해 주간 점검 시간을 줄여보세요.");
        }

        String tracking = buildTrackingPromise(topCategory);

        List<String> lines = new ArrayList<>();
        lines.add(diagnosis);
        lines.add(evidence1);
        lines.add(evidence2);
        lines.add(evidence3);
        lines.addAll(actions);
        lines.add(tracking);

        return lines.stream()
                .filter(line -> line != null && !line.isBlank())
                .collect(Collectors.joining("\n"));
    }

    private boolean containsType(List<ChatAnalysisResult.AnomalyPattern> anomalies, String type) {
        if (anomalies == null || anomalies.isEmpty()) {
            return false;
        }
        return anomalies.stream().anyMatch(anomaly -> type.equals(anomaly.type()));
    }

    private double calculateRecentMonthChangePercent(
            List<ChatAnalysisResult.MonthlySpending> monthly,
            ChatAnalysisResult.PeriodComparison periodComparison
    ) {
        if (monthly == null || monthly.size() < 2) {
            return periodComparison == null ? 0.0 : periodComparison.changeRate();
        }

        ChatAnalysisResult.MonthlySpending previous = monthly.get(monthly.size() - 2);
        ChatAnalysisResult.MonthlySpending recent = monthly.get(monthly.size() - 1);
        if (previous.amount() == 0L) {
            return recent.amount() == 0L ? 0.0 : 100.0;
        }

        return roundOneDecimal(((double) (recent.amount() - previous.amount()) / previous.amount()) * 100.0);
    }

    private String buildPeriodComparisonEvidence(
            List<ChatAnalysisResult.MonthlySpending> monthly,
            List<ChatAnalysisResult.AnomalyPattern> anomalies,
            ChatAnalysisResult.PeriodComparison periodComparison
    ) {
        StringBuilder evidence = new StringBuilder("근거2: ");
        if (monthly == null || monthly.size() < 2) {
            if (periodComparison != null) {
                evidence.append(String.format(
                        "직전 동기간 %,d원(%d건) 대비 현재 %,d원(%d건), 변화율은 %+,.1f%%입니다.",
                        periodComparison.previousAmount(),
                        periodComparison.previousCount(),
                        periodComparison.currentAmount(),
                        periodComparison.currentCount(),
                        periodComparison.changeRate()
                ));
            } else {
                evidence.append("전월 비교를 계산할 월 데이터가 충분하지 않습니다.");
            }
        } else {
            ChatAnalysisResult.MonthlySpending previous = monthly.get(monthly.size() - 2);
            ChatAnalysisResult.MonthlySpending recent = monthly.get(monthly.size() - 1);
            double mom = calculateRecentMonthChangePercent(monthly, periodComparison);
            evidence.append(String.format(
                    "최근 월은 %s %,d원이고 직전 월 %s %,d원 대비 %+,.1f%%입니다.",
                    ChatResponseTextFormatter.formatUnitLabel(recent.month()),
                    recent.amount(),
                    ChatResponseTextFormatter.formatUnitLabel(previous.month()),
                    previous.amount(),
                    mom
            ));
        }

        anomalies.stream()
                .filter(anomaly -> "SURGE".equals(anomaly.type()))
                .findFirst()
                .ifPresent(anomaly -> evidence.append(" 동기간 비교에서는 ")
                        .append(anomaly.description())
                        .append(" "));

        return evidence.toString().trim();
    }

    private String buildContributionEvidence(
            ChatAnalysisResult.CategorySpending topCategory,
            MerchantContribution topMerchant
    ) {
        if (topCategory == null && topMerchant == null) {
            return "근거3: 카테고리 및 가맹점 기여도를 계산할 데이터가 부족합니다.";
        }
        if (topCategory == null) {
            return String.format("근거3: 최다 가맹점은 '%s'로 %,d원(%.1f%%)을 차지합니다.",
                    topMerchant.merchantName(),
                    topMerchant.amount(),
                    topMerchant.percent());
        }
        if (topMerchant == null) {
            return String.format("근거3: 최다 카테고리는 '%s'로 %,d원(%.1f%%)을 차지합니다.",
                    topCategory.categoryName(),
                    topCategory.amount(),
                    topCategory.percent());
        }

        return String.format(
                "근거3: 최다 카테고리는 '%s' %,d원(%.1f%%), 최다 가맹점은 '%s' %,d원(%.1f%%)입니다.",
                topCategory.categoryName(),
                topCategory.amount(),
                topCategory.percent(),
                topMerchant.merchantName(),
                topMerchant.amount(),
                topMerchant.percent()
        );
    }

    private MerchantContribution findTopMerchantContribution(
            List<ChatPaymentContext.PaymentTransaction> transactions,
            long totalAmount
    ) {
        if (transactions == null || transactions.isEmpty() || totalAmount <= 0L) {
            return null;
        }

        Map<String, MerchantAccumulator> merchantMap = new LinkedHashMap<>();
        for (ChatPaymentContext.PaymentTransaction tx : transactions) {
            String merchant = tx.merchantName();
            if (merchant == null || merchant.isBlank()) {
                continue;
            }
            merchantMap.computeIfAbsent(merchant, ignored -> new MerchantAccumulator()).add(tx.amount());
        }

        if (merchantMap.isEmpty()) {
            return null;
        }

        Map.Entry<String, MerchantAccumulator> top = merchantMap.entrySet().stream()
                .max(Comparator.comparingLong(entry -> entry.getValue().amount()))
                .orElse(null);
        if (top == null) {
            return null;
        }

        double percent = roundOneDecimal(((double) top.getValue().amount() / totalAmount) * 100.0);
        return new MerchantContribution(
                top.getKey(),
                top.getValue().amount(),
                top.getValue().count(),
                percent
        );
    }

    private long recommendCategoryCap(long topCategoryAmount) {
        long baseline = Math.max(10_000L, topCategoryAmount);
        long reduced = Math.round(baseline * 0.9);
        return roundDownToThousand(Math.max(10_000L, reduced));
    }

    private String buildTrackingPromise(ChatAnalysisResult.CategorySpending topCategory) {
        LocalDate reviewDate = LocalDate.now().plusWeeks(2);
        String reviewDateText = ChatResponseTextFormatter.formatUnitLabel(reviewDate.toString());
        if (topCategory == null) {
            return String.format(
                    "추적: %s에 다시 점검하고, 총지출과 상위 지출 1개 항목의 증감 여부를 기준으로 다음 계획을 조정하겠습니다.",
                    reviewDateText
            );
        }

        double targetPercent = Math.max(0.0, roundOneDecimal(topCategory.percent() - 5.0));
        return String.format(
                "추적: %s에 다시 점검하고, '%s' 비중을 현재 %.1f%%에서 %.1f%% 이하로 낮추는 것을 1차 목표로 하겠습니다.",
                reviewDateText,
                topCategory.categoryName(),
                topCategory.percent(),
                targetPercent
        );
    }

    private double roundOneDecimal(double value) {
        return Math.round(value * 10.0) / 10.0;
    }

    private long roundDownToThousand(long value) {
        return (value / 1_000L) * 1_000L;
    }

    private static class MerchantAccumulator {
        private long amount;
        private int count;

        void add(long value) {
            this.amount += value;
            this.count++;
        }

        long amount() {
            return amount;
        }

        int count() {
            return count;
        }
    }

    private record MerchantContribution(
            String merchantName,
            long amount,
            int count,
            double percent
    ) {
    }
}
