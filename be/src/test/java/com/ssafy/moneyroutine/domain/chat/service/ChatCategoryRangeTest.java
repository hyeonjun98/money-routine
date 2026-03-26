package com.ssafy.moneyroutine.domain.chat.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.ssafy.moneyroutine.domain.chat.entity.ChatAnalysisResult;
import com.ssafy.moneyroutine.domain.chat.entity.ChatIntent;
import com.ssafy.moneyroutine.domain.chat.entity.ChatIntentType;
import com.ssafy.moneyroutine.domain.chat.entity.ChatPaymentContext;
import com.ssafy.moneyroutine.domain.chat.entity.ChatResponseStrategyInput;
import com.ssafy.moneyroutine.domain.chat.service.analysis.ChatAnalysisEngine;
import com.ssafy.moneyroutine.domain.chat.service.response.CategoryIntentResponseStrategy;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ChatCategoryRangeTest {

    private final ChatAnalysisEngine chatAnalysisEngine = new ChatAnalysisEngine();
    private final CategoryIntentResponseStrategy categoryIntentResponseStrategy =
            new CategoryIntentResponseStrategy();

    @Test
    @DisplayName("category response uses all transactions in range including middle month")
    void categoryResponse_usesAllMonthsInRange() {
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
                        20_000L,
                        "B",
                        "C1",
                        "교통",
                        "CARD",
                        "PAYMENT"
                ),
                new ChatPaymentContext.PaymentTransaction(
                        "TX-3",
                        LocalDate.of(2026, 3, 12),
                        null,
                        15_000L,
                        "C",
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
                        result.categories().stream()
                                .map(item -> new ChatPaymentContext.CategoryTotal(
                                        item.categoryId(),
                                        item.categoryName(),
                                        item.amount(),
                                        item.count(),
                                        item.percent()
                                ))
                                .toList()
                ),
                result
        );

        ChatResponseStrategyInput input = new ChatResponseStrategyInput(
                ChatIntent.of(ChatIntentType.CATEGORY, 0.9, "test"),
                context,
                "1~3월 중 제일 많은 카테고리 알려줘"
        );

        String reply = categoryIntentResponseStrategy.respond(input);

        assertThat(reply).contains("교통");
        assertThat(reply).contains("30,000원");
        assertThat(reply).contains("66.7%");
    }
}
