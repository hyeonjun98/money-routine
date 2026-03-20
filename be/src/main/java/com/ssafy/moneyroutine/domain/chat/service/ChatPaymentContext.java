package com.ssafy.moneyroutine.domain.chat.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record ChatPaymentContext(
        PeriodInfo period,
        boolean dataAvailable,
        List<PaymentTransaction> transactions,
        Summary summary,
        ChatAnalysisResult analysis
) {

    public static ChatPaymentContext empty(ChatPeriod period) {
        return new ChatPaymentContext(
                new PeriodInfo(period.description(), period.startDate(), period.endDate()),
                false,
                List.of(),
                new Summary(0L, 0, List.of(), List.of()),
                ChatAnalysisResult.empty()
        );
    }

    public record PeriodInfo(
            String description,
            LocalDate startDate,
            LocalDate endDate
    ) {
    }

    public record PaymentTransaction(
            String transactionUniqueNo,
            LocalDate transactionDate,
            LocalTime transactionTime,
            long amount,
            String merchantName,
            String categoryId,
            String categoryName,
            String sourceType,
            String transactionType
    ) {
    }

    public record Summary(
            long totalAmount,
            int totalCount,
            List<MonthlyTotal> byMonth,
            List<CategoryTotal> byCategory
    ) {
    }

    public record MonthlyTotal(
            String month,
            long amount,
            int count
    ) {
    }

    public record CategoryTotal(
            String categoryId,
            String categoryName,
            long amount,
            int count,
            double percent
    ) {
    }
}

