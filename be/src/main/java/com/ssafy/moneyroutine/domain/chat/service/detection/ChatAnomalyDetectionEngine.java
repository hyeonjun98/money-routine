package com.ssafy.moneyroutine.domain.chat.service.detection;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.ssafy.moneyroutine.domain.chat.entity.ChatAnalysisResult;
import com.ssafy.moneyroutine.domain.chat.entity.ChatPaymentContext;
import org.springframework.stereotype.Component;

@Component
public class ChatAnomalyDetectionEngine {

    private static final double SURGE_RATIO_THRESHOLD = 1.5;
    private static final long SURGE_MINIMUM_DIFF = 100_000L;

    private static final double OUTLIER_STD_MULTIPLIER = 2.5;
    private static final long OUTLIER_MIN_AMOUNT = 100_000L;
    private static final int OUTLIER_MIN_TX_COUNT = 4;

    private static final double CATEGORY_BIAS_THRESHOLD_PERCENT = 40.0;
    private static final int CATEGORY_BIAS_MIN_TX_COUNT = 5;

    public List<ChatAnalysisResult.AnomalyPattern> detect(
            List<ChatPaymentContext.PaymentTransaction> currentTransactions,
            List<ChatPaymentContext.PaymentTransaction> previousTransactions,
            ChatAnalysisResult analysis
    ) {
        List<ChatAnalysisResult.AnomalyPattern> patterns = new ArrayList<>();

        detectSurgePattern(currentTransactions, previousTransactions).ifPresent(patterns::add);
        detectSingleOutlierPattern(currentTransactions).ifPresent(patterns::add);
        detectCategoryBiasPattern(analysis).ifPresent(patterns::add);

        return patterns;
    }

    private java.util.Optional<ChatAnalysisResult.AnomalyPattern> detectSurgePattern(
            List<ChatPaymentContext.PaymentTransaction> currentTransactions,
            List<ChatPaymentContext.PaymentTransaction> previousTransactions
    ) {
        long currentTotal = sumAmount(currentTransactions);
        long previousTotal = sumAmount(previousTransactions);

        if (currentTotal <= 0 || previousTotal <= 0) {
            return java.util.Optional.empty();
        }

        double ratio = (double) currentTotal / previousTotal;
        long diff = currentTotal - previousTotal;

        if (ratio < SURGE_RATIO_THRESHOLD || diff < SURGE_MINIMUM_DIFF) {
            return java.util.Optional.empty();
        }

        String severity = ratio >= 2.0 ? "HIGH" : "MEDIUM";
        String description = String.format(
                "직전 동기간 대비 지출이 %.1f배 증가했습니다. (직전 %,d원 → 현재 %,d원)",
                ratio,
                previousTotal,
                currentTotal
        );

        return java.util.Optional.of(new ChatAnalysisResult.AnomalyPattern(
                "SURGE",
                "급증 패턴 감지",
                description,
                severity
        ));
    }

    private java.util.Optional<ChatAnalysisResult.AnomalyPattern> detectSingleOutlierPattern(
            List<ChatPaymentContext.PaymentTransaction> transactions
    ) {
        if (transactions == null || transactions.size() < OUTLIER_MIN_TX_COUNT) {
            return java.util.Optional.empty();
        }

        List<Long> amounts = transactions.stream()
                .map(ChatPaymentContext.PaymentTransaction::amount)
                .toList();

        double mean = amounts.stream().mapToLong(Long::longValue).average().orElse(0.0);
        double variance = amounts.stream()
                .mapToDouble(amount -> {
                    double diff = amount - mean;
                    return diff * diff;
                })
                .average()
                .orElse(0.0);
        double std = Math.sqrt(variance);

        double statisticalThreshold = mean + (OUTLIER_STD_MULTIPLIER * std);
        long threshold = Math.max((long) Math.ceil(statisticalThreshold), OUTLIER_MIN_AMOUNT);

        List<ChatPaymentContext.PaymentTransaction> outliers = transactions.stream()
                .filter(tx -> tx.amount() >= threshold)
                .sorted(Comparator.comparingLong(ChatPaymentContext.PaymentTransaction::amount).reversed())
                .toList();

        if (outliers.isEmpty()) {
            return java.util.Optional.empty();
        }

        ChatPaymentContext.PaymentTransaction top = outliers.get(0);
        String severity = top.amount() >= threshold * 2L ? "HIGH" : "MEDIUM";
        String description = String.format(
                "단건 이상치가 감지되었습니다. 최대 %,d원(기준선 %,d원), 이상치 %d건",
                top.amount(),
                threshold,
                outliers.size()
        );

        return java.util.Optional.of(new ChatAnalysisResult.AnomalyPattern(
                "SINGLE_OUTLIER",
                "단건 이상치 감지",
                description,
                severity
        ));
    }

    private java.util.Optional<ChatAnalysisResult.AnomalyPattern> detectCategoryBiasPattern(ChatAnalysisResult analysis) {
        if (analysis == null || analysis.topCategory() == null) {
            return java.util.Optional.empty();
        }
        if (analysis.totalPaymentCount() < CATEGORY_BIAS_MIN_TX_COUNT) {
            return java.util.Optional.empty();
        }

        ChatAnalysisResult.CategorySpending topCategory = analysis.topCategory();
        if (topCategory.percent() < CATEGORY_BIAS_THRESHOLD_PERCENT) {
            return java.util.Optional.empty();
        }

        String severity = topCategory.percent() >= 55.0 ? "HIGH" : "MEDIUM";
        String description = String.format(
                "카테고리 편중이 감지되었습니다. '%s' 비중이 %.1f%% 입니다.",
                topCategory.categoryName(),
                topCategory.percent()
        );

        return java.util.Optional.of(new ChatAnalysisResult.AnomalyPattern(
                "CATEGORY_BIAS",
                "카테고리 편중 감지",
                description,
                severity
        ));
    }

    private long sumAmount(List<ChatPaymentContext.PaymentTransaction> transactions) {
        if (transactions == null || transactions.isEmpty()) {
            return 0L;
        }
        return transactions.stream().mapToLong(ChatPaymentContext.PaymentTransaction::amount).sum();
    }
}
