package com.ssafy.moneyroutine.domain.chat.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.ssafy.moneyroutine.domain.chat.entity.ChatAnalysisResult;
import com.ssafy.moneyroutine.domain.chat.entity.ChatIntent;
import com.ssafy.moneyroutine.domain.chat.entity.ChatIntentType;
import com.ssafy.moneyroutine.domain.chat.entity.ChatPaymentContext;
import com.ssafy.moneyroutine.domain.chat.entity.ChatResponseStrategyInput;
import com.ssafy.moneyroutine.domain.chat.service.response.AdviceIntentResponseStrategy;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ChatAdviceIntentResponseStrategyTest {

    private final AdviceIntentResponseStrategy strategy = new AdviceIntentResponseStrategy();

    @Test
    @DisplayName("builds detailed advice with diagnosis, evidences, actions and tracking")
    void respond_buildsDetailedAdvice() {
        ChatAnalysisResult.CategorySpending topCategory =
                new ChatAnalysisResult.CategorySpending("C1", "교통", 210_000L, 5, 48.8);
        ChatAnalysisResult analysis = new ChatAnalysisResult(
                430_000L,
                9,
                List.of(
                        new ChatAnalysisResult.MonthlySpending("2026-01", 100_000L, 2),
                        new ChatAnalysisResult.MonthlySpending("2026-02", 150_000L, 3),
                        new ChatAnalysisResult.MonthlySpending("2026-03", 180_000L, 4)
                ),
                new ChatAnalysisResult.Trend(List.of(), List.of(), List.of()),
                List.of(topCategory),
                topCategory,
                List.of(
                        new ChatAnalysisResult.AnomalyPattern(
                                "SURGE",
                                "급증 패턴 감지",
                                "직전 동기간 대비 지출이 1.8배 증가했습니다. (직전 240,000원 → 현재 430,000원)",
                                "MEDIUM"
                        ),
                        new ChatAnalysisResult.AnomalyPattern(
                                "SINGLE_OUTLIER",
                                "단건 이상치 감지",
                                "단건 이상치가 감지되었습니다. 최대 120,000원, 이상치 1건",
                                "MEDIUM"
                        )
                ),
                new ChatAnalysisResult.PeriodComparison(430_000L, 9, 240_000L, 7, 79.2)
        );

        ChatPaymentContext context = new ChatPaymentContext(
                new ChatPaymentContext.PeriodInfo(
                        "2026-01 ~ 2026-03",
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2026, 3, 31)
                ),
                true,
                List.of(
                        new ChatPaymentContext.PaymentTransaction(
                                "TX-1", LocalDate.of(2026, 1, 3), null, 70_000L,
                                "A주유소", "C1", "교통", "CARD", "결제"
                        ),
                        new ChatPaymentContext.PaymentTransaction(
                                "TX-2", LocalDate.of(2026, 2, 8), null, 80_000L,
                                "A주유소", "C1", "교통", "CARD", "결제"
                        ),
                        new ChatPaymentContext.PaymentTransaction(
                                "TX-3", LocalDate.of(2026, 3, 10), null, 60_000L,
                                "택시", "C1", "교통", "CARD", "결제"
                        ),
                        new ChatPaymentContext.PaymentTransaction(
                                "TX-4", LocalDate.of(2026, 3, 16), null, 120_000L,
                                "마트", "C2", "생활", "CARD", "결제"
                        ),
                        new ChatPaymentContext.PaymentTransaction(
                                "TX-5", LocalDate.of(2026, 3, 18), null, 100_000L,
                                "식당", "C3", "외식", "CARD", "결제"
                        )
                ),
                new ChatPaymentContext.Summary(
                        430_000L,
                        9,
                        List.of(
                                new ChatPaymentContext.MonthlyTotal("2026-01", 100_000L, 2),
                                new ChatPaymentContext.MonthlyTotal("2026-02", 150_000L, 3),
                                new ChatPaymentContext.MonthlyTotal("2026-03", 180_000L, 4)
                        ),
                        List.of(
                                new ChatPaymentContext.CategoryTotal("C1", "교통", 210_000L, 5, 48.8)
                        )
                ),
                analysis
        );

        String reply = strategy.respond(new ChatResponseStrategyInput(
                ChatIntent.of(ChatIntentType.ADVICE, 0.9, "test"),
                context,
                "소비 습관 조언해줘"
        ));

        assertThat(reply).contains("진단:");
        assertThat(reply).contains("근거1:");
        assertThat(reply).contains("근거2:");
        assertThat(reply).contains("근거3:");
        assertThat(reply).contains("행동1:");
        assertThat(reply).contains("행동2:");
        assertThat(reply).contains("행동3:");
        assertThat(reply).contains("추적:");
        assertThat(reply).contains("\n근거1:");
        assertThat(reply).contains("\n행동1:");
        assertThat(reply).contains("교통");
        assertThat(reply).contains("2026년 01월 100,000원(2건)");
        assertThat(reply).contains("2026년 03월 180,000원(4건)");
    }
}
