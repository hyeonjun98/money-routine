package com.ssafy.moneyroutine.domain.chat.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.ssafy.moneyroutine.domain.chat.entity.ChatAnalysisResult;
import com.ssafy.moneyroutine.domain.chat.entity.ChatIntent;
import com.ssafy.moneyroutine.domain.chat.entity.ChatIntentType;
import com.ssafy.moneyroutine.domain.chat.entity.ChatPaymentContext;
import com.ssafy.moneyroutine.domain.chat.entity.ChatResponseStrategyInput;
import com.ssafy.moneyroutine.domain.chat.service.analysis.ChatAnalysisEngine;
import com.ssafy.moneyroutine.domain.chat.service.response.TrendIntentResponseStrategy;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ChatTrendRangeTest {

    private final ChatAnalysisEngine chatAnalysisEngine = new ChatAnalysisEngine();
    private final TrendIntentResponseStrategy trendIntentResponseStrategy = new TrendIntentResponseStrategy();

    @Test
    @DisplayName("fills missing middle month with zero when analyzing a month range")
    void analyze_fillsMissingMiddleMonth() {
        List<ChatPaymentContext.PaymentTransaction> transactions = List.of(
                new ChatPaymentContext.PaymentTransaction(
                        "TX-1",
                        LocalDate.of(2026, 1, 10),
                        null,
                        10_000L,
                        "A",
                        "C1",
                        "교통",
                        "CARD",
                        "PAYMENT"
                ),
                new ChatPaymentContext.PaymentTransaction(
                        "TX-2",
                        LocalDate.of(2026, 3, 12),
                        null,
                        30_000L,
                        "B",
                        "C2",
                        "생활",
                        "CARD",
                        "PAYMENT"
                )
        );

        ChatAnalysisResult result = chatAnalysisEngine.analyze(
                transactions,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 3, 31)
        );

        assertThat(result.monthlyTotals())
                .extracting(ChatAnalysisResult.MonthlySpending::month)
                .containsExactly("2026-01", "2026-02", "2026-03");
        assertThat(result.monthlyTotals())
                .extracting(ChatAnalysisResult.MonthlySpending::amount)
                .containsExactly(10_000L, 0L, 30_000L);
        assertThat(result.trend().monthly())
                .extracting(ChatAnalysisResult.TrendPoint::unit)
                .containsExactly("2026-01", "2026-02", "2026-03");
        assertThat(result.trend().monthly())
                .extracting(ChatAnalysisResult.TrendPoint::amount)
                .containsExactly(10_000L, 0L, 30_000L);
    }

    @Test
    @DisplayName("trend response includes every month in requested range")
    void trendResponse_includesEveryMonthInRange() {
        List<ChatPaymentContext.PaymentTransaction> transactions = List.of(
                new ChatPaymentContext.PaymentTransaction(
                        "TX-1",
                        LocalDate.of(2026, 1, 10),
                        null,
                        10_000L,
                        "A",
                        "C1",
                        "교통",
                        "CARD",
                        "PAYMENT"
                ),
                new ChatPaymentContext.PaymentTransaction(
                        "TX-2",
                        LocalDate.of(2026, 3, 12),
                        null,
                        30_000L,
                        "B",
                        "C2",
                        "생활",
                        "CARD",
                        "PAYMENT"
                )
        );

        ChatAnalysisResult result = chatAnalysisEngine.analyze(
                transactions,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 3, 31)
        );

        ChatPaymentContext context = new ChatPaymentContext(
                new ChatPaymentContext.PeriodInfo(
                        "2026-01 ~ 2026-03",
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2026, 3, 31)
                ),
                true,
                transactions,
                new ChatPaymentContext.Summary(
                        result.totalPaymentAmount(),
                        result.totalPaymentCount(),
                        result.monthlyTotals().stream()
                                .map(item -> new ChatPaymentContext.MonthlyTotal(item.month(), item.amount(), item.count()))
                                .toList(),
                        List.of()
                ),
                result
        );

        ChatResponseStrategyInput input = new ChatResponseStrategyInput(
                ChatIntent.of(ChatIntentType.TREND, 0.9, "test"),
                context,
                "1월부터 3월까지 소비 추이 분석해줘"
        );

        String reply = trendIntentResponseStrategy.respond(input);

        assertThat(reply).contains("2026년 01월 10,000원(1건)");
        assertThat(reply).contains("2026년 02월 0원(0건)");
        assertThat(reply).contains("2026년 03월 30,000원(1건)");
    }

    @Test
    @DisplayName("uses actual middle month spending when transactions exist in the middle month")
    void analyze_usesMiddleMonthWhenPresent() {
        List<ChatPaymentContext.PaymentTransaction> transactions = List.of(
                new ChatPaymentContext.PaymentTransaction(
                        "TX-1",
                        LocalDate.of(2026, 1, 10),
                        null,
                        10_000L,
                        "A",
                        "C1",
                        "교통",
                        "CARD",
                        "PAYMENT"
                ),
                new ChatPaymentContext.PaymentTransaction(
                        "TX-2",
                        LocalDate.of(2026, 2, 5),
                        null,
                        15_000L,
                        "B",
                        "C2",
                        "생활",
                        "CARD",
                        "PAYMENT"
                ),
                new ChatPaymentContext.PaymentTransaction(
                        "TX-3",
                        LocalDate.of(2026, 3, 12),
                        null,
                        30_000L,
                        "C",
                        "C3",
                        "외식",
                        "CARD",
                        "PAYMENT"
                )
        );

        ChatAnalysisResult result = chatAnalysisEngine.analyze(
                transactions,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 3, 31)
        );

        assertThat(result.monthlyTotals())
                .extracting(ChatAnalysisResult.MonthlySpending::month)
                .containsExactly("2026-01", "2026-02", "2026-03");
        assertThat(result.monthlyTotals())
                .extracting(ChatAnalysisResult.MonthlySpending::amount)
                .containsExactly(10_000L, 15_000L, 30_000L);
        assertThat(result.monthlyTotals())
                .extracting(ChatAnalysisResult.MonthlySpending::count)
                .containsExactly(1, 1, 1);
    }
}
