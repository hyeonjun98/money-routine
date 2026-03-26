package com.ssafy.moneyroutine.domain.chat.entity;

import java.util.List;

public record ChatAnalysisResult(
        long totalPaymentAmount,
        int totalPaymentCount,
        List<MonthlySpending> monthlyTotals,
        Trend trend,
        List<CategorySpending> categories,
        CategorySpending topCategory,
        List<AnomalyPattern> anomalies,
        PeriodComparison periodComparison
) {

    public static ChatAnalysisResult empty() {
        return new ChatAnalysisResult(
                0L,
                0,
                List.of(),
                new Trend(List.of(), List.of(), List.of()),
                List.of(),
                null,
                List.of(),
                null
        );
    }

    public ChatAnalysisResult withAnomalies(List<AnomalyPattern> anomalies) {
        return new ChatAnalysisResult(
                totalPaymentAmount,
                totalPaymentCount,
                monthlyTotals,
                trend,
                categories,
                topCategory,
                anomalies == null ? List.of() : anomalies,
                periodComparison
        );
    }

    public ChatAnalysisResult withPeriodComparison(PeriodComparison periodComparison) {
        return new ChatAnalysisResult(
                totalPaymentAmount,
                totalPaymentCount,
                monthlyTotals,
                trend,
                categories,
                topCategory,
                anomalies,
                periodComparison
        );
    }

    public record MonthlySpending(
            String month,
            long amount,
            int count
    ) {
    }

    public record Trend(
            List<TrendPoint> monthly,
            List<TrendPoint> weekly,
            List<TrendPoint> daily
    ) {
    }

    public record TrendPoint(
            String unit,
            long amount,
            int count
    ) {
    }

    public record CategorySpending(
            String categoryId,
            String categoryName,
            long amount,
            int count,
            double percent
    ) {
    }

    public record AnomalyPattern(
            String type,
            String title,
            String description,
            String severity
    ) {
    }

    public record PeriodComparison(
            long currentAmount,
            int currentCount,
            long previousAmount,
            int previousCount,
            double changeRate
    ) {
    }
}
