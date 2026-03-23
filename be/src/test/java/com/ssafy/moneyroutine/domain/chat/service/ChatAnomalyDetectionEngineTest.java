package com.ssafy.moneyroutine.domain.chat.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.ssafy.moneyroutine.domain.chat.entity.ChatAnalysisResult;
import com.ssafy.moneyroutine.domain.chat.entity.ChatPaymentContext;
import com.ssafy.moneyroutine.domain.chat.service.detection.ChatAnomalyDetectionEngine;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ChatAnomalyDetectionEngineTest {

    private final ChatAnomalyDetectionEngine engine = new ChatAnomalyDetectionEngine();

    @Test
    @DisplayName("detects surge pattern compared with previous same period")
    void detect_surgePattern() {
        List<ChatPaymentContext.PaymentTransaction> current = List.of(
                tx("C1", 100_000L, "A"),
                tx("C2", 120_000L, "A"),
                tx("C3", 80_000L, "B")
        );
        List<ChatPaymentContext.PaymentTransaction> previous = List.of(
                tx("P1", 50_000L, "A"),
                tx("P2", 60_000L, "B")
        );

        ChatAnalysisResult analysis = analysis(300_000L, 3, 50.0);

        List<ChatAnalysisResult.AnomalyPattern> patterns = engine.detect(current, previous, analysis);

        assertThat(patterns).extracting(ChatAnalysisResult.AnomalyPattern::type).contains("SURGE");
    }

    @Test
    @DisplayName("detects single outlier pattern")
    void detect_singleOutlierPattern() {
        List<ChatPaymentContext.PaymentTransaction> current = List.of(
                tx("T1", 10_000L, "A"),
                tx("T2", 10_000L, "A"),
                tx("T3", 10_000L, "A"),
                tx("T4", 10_000L, "A"),
                tx("T5", 10_000L, "A"),
                tx("T6", 10_000L, "A"),
                tx("T7", 10_000L, "A"),
                tx("T8", 10_000L, "A"),
                tx("T9", 10_000L, "A"),
                tx("T10", 300_000L, "B")
        );

        ChatAnalysisResult analysis = analysis(390_000L, 10, 30.0);

        List<ChatAnalysisResult.AnomalyPattern> patterns = engine.detect(current, List.of(), analysis);

        assertThat(patterns).extracting(ChatAnalysisResult.AnomalyPattern::type).contains("SINGLE_OUTLIER");
    }

    @Test
    @DisplayName("detects category bias pattern")
    void detect_categoryBiasPattern() {
        ChatAnalysisResult analysis = analysis(500_000L, 10, 70.0);

        List<ChatAnalysisResult.AnomalyPattern> patterns = engine.detect(List.of(), List.of(), analysis);

        assertThat(patterns).extracting(ChatAnalysisResult.AnomalyPattern::type).contains("CATEGORY_BIAS");
    }

    private ChatAnalysisResult analysis(long totalAmount, int totalCount, double topCategoryPercent) {
        ChatAnalysisResult.CategorySpending topCategory = new ChatAnalysisResult.CategorySpending(
                "CAT-A",
                "생활",
                Math.round(totalAmount * (topCategoryPercent / 100.0)),
                Math.max(1, totalCount / 2),
                topCategoryPercent
        );
        return new ChatAnalysisResult(
                totalAmount,
                totalCount,
                List.of(),
                new ChatAnalysisResult.Trend(List.of(), List.of(), List.of()),
                List.of(topCategory),
                topCategory,
                List.of()
        );
    }

    private ChatPaymentContext.PaymentTransaction tx(String uniqueNo, long amount, String categoryId) {
        return new ChatPaymentContext.PaymentTransaction(
                uniqueNo,
                LocalDate.of(2026, 3, 20),
                LocalTime.NOON,
                amount,
                "merchant",
                categoryId,
                categoryId,
                "CARD",
                "PAYMENT"
        );
    }
}
