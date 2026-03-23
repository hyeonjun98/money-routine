package com.ssafy.moneyroutine.domain.chat.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.ssafy.moneyroutine.domain.chat.entity.ChatAnalysisResult;
import com.ssafy.moneyroutine.domain.chat.entity.ChatPaymentContext;
import com.ssafy.moneyroutine.domain.chat.service.analysis.ChatAnalysisEngine;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ChatAnalysisEngineTest {

    private final ChatAnalysisEngine chatAnalysisEngine = new ChatAnalysisEngine();

    @Test
    @DisplayName("returns empty analysis for empty transactions")
    void analyze_emptyTransactions_returnsEmpty() {
        ChatAnalysisResult result = chatAnalysisEngine.analyze(List.of());

        assertThat(result).isEqualTo(ChatAnalysisResult.empty());
    }

    @Test
    @DisplayName("computes total monthly trend category and top category")
    void analyze_calculatesAllRequiredFields() {
        List<ChatPaymentContext.PaymentTransaction> transactions = List.of(
                tx("TX-1", LocalDate.of(2026, 1, 5), 10_000L, "CAT-A", "A"),
                tx("TX-2", LocalDate.of(2026, 1, 6), 20_000L, "CAT-B", "B"),
                tx("TX-3", LocalDate.of(2026, 1, 6), 5_000L, "CAT-A", "A"),
                tx("TX-4", LocalDate.of(2026, 2, 1), 30_000L, "CAT-B", "B")
        );

        ChatAnalysisResult result = chatAnalysisEngine.analyze(transactions);

        assertThat(result.totalPaymentAmount()).isEqualTo(65_000L);
        assertThat(result.totalPaymentCount()).isEqualTo(4);

        assertThat(result.monthlyTotals())
                .extracting(ChatAnalysisResult.MonthlySpending::month, ChatAnalysisResult.MonthlySpending::amount,
                        ChatAnalysisResult.MonthlySpending::count)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("2026-01", 35_000L, 3),
                        org.assertj.core.groups.Tuple.tuple("2026-02", 30_000L, 1)
                );

        assertThat(result.trend().monthly())
                .extracting(ChatAnalysisResult.TrendPoint::unit, ChatAnalysisResult.TrendPoint::amount)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("2026-01", 35_000L),
                        org.assertj.core.groups.Tuple.tuple("2026-02", 30_000L)
                );

        assertThat(result.trend().weekly())
                .extracting(ChatAnalysisResult.TrendPoint::unit, ChatAnalysisResult.TrendPoint::amount,
                        ChatAnalysisResult.TrendPoint::count)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("2026-W02", 35_000L, 3),
                        org.assertj.core.groups.Tuple.tuple("2026-W05", 30_000L, 1)
                );

        assertThat(result.trend().daily())
                .extracting(ChatAnalysisResult.TrendPoint::unit, ChatAnalysisResult.TrendPoint::amount,
                        ChatAnalysisResult.TrendPoint::count)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("2026-01-05", 10_000L, 1),
                        org.assertj.core.groups.Tuple.tuple("2026-01-06", 25_000L, 2),
                        org.assertj.core.groups.Tuple.tuple("2026-02-01", 30_000L, 1)
                );

        assertThat(result.categories())
                .extracting(ChatAnalysisResult.CategorySpending::categoryName, ChatAnalysisResult.CategorySpending::amount,
                        ChatAnalysisResult.CategorySpending::count, ChatAnalysisResult.CategorySpending::percent)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("B", 50_000L, 2, 76.9d),
                        org.assertj.core.groups.Tuple.tuple("A", 15_000L, 2, 23.1d)
                );

        assertThat(result.topCategory()).isNotNull();
        assertThat(result.topCategory().categoryId()).isEqualTo("CAT-B");
        assertThat(result.topCategory().categoryName()).isEqualTo("B");
        assertThat(result.topCategory().amount()).isEqualTo(50_000L);
    }

    private ChatPaymentContext.PaymentTransaction tx(
            String uniqueNo,
            LocalDate date,
            long amount,
            String categoryId,
            String categoryName
    ) {
        return new ChatPaymentContext.PaymentTransaction(
                uniqueNo,
                date,
                LocalTime.NOON,
                amount,
                "merchant",
                categoryId,
                categoryName,
                "CARD",
                "PAYMENT"
        );
    }
}
