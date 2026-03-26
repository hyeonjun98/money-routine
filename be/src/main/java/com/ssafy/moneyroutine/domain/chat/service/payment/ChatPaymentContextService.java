package com.ssafy.moneyroutine.domain.chat.service.payment;

import com.ssafy.moneyroutine.domain.chat.entity.ChatPaymentContext;
import com.ssafy.moneyroutine.domain.chat.entity.ChatPeriod;
import com.ssafy.moneyroutine.domain.chat.service.analysis.ChatAnalysisEngine;
import com.ssafy.moneyroutine.domain.chat.entity.ChatAnalysisResult;
import com.ssafy.moneyroutine.domain.chat.service.detection.ChatAnomalyDetectionEngine;
import com.ssafy.moneyroutine.domain.transaction.entity.SourceType;
import com.ssafy.moneyroutine.domain.transaction.entity.Transaction;
import com.ssafy.moneyroutine.domain.transaction.repository.TransactionRepository;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ChatPaymentContextService {

    private static final String NONE_CATEGORY_ID = "NONE";

    private final TransactionRepository transactionRepository;
    private final ChatCategoryNameResolver categoryNameResolver;
    private final ChatAnalysisEngine chatAnalysisEngine;
    private final ChatAnomalyDetectionEngine chatAnomalyDetectionEngine;

    @Transactional(readOnly = true)
    public ChatPaymentContext build(Long memberId, ChatPeriod period) {
        List<Transaction> payments = transactionRepository
                .findAllByMemberIdAndSourceTypeAndTransactionDateBetweenOrderByTransactionDateDescTransactionTimeDesc(
                        memberId, SourceType.CARD, period.startDate(), period.endDate());

        if (payments.isEmpty()) {
            return ChatPaymentContext.empty(period);
        }

        List<ChatPaymentContext.PaymentTransaction> normalized = payments.stream()
                .map(this::toPaymentTransaction)
                .toList();

        ChatAnalysisResult analysis = chatAnalysisEngine.analyze(
                normalized,
                period.startDate(),
                period.endDate()
        );

        ChatPeriod previousPeriod = toPreviousSameLengthPeriod(period);
        List<ChatPaymentContext.PaymentTransaction> previousNormalized = transactionRepository
                .findAllByMemberIdAndSourceTypeAndTransactionDateBetweenOrderByTransactionDateDescTransactionTimeDesc(
                        memberId,
                        SourceType.CARD,
                        previousPeriod.startDate(),
                        previousPeriod.endDate())
                .stream()
                .map(this::toPaymentTransaction)
                .toList();

        List<ChatAnalysisResult.AnomalyPattern> anomalies =
                chatAnomalyDetectionEngine.detect(normalized, previousNormalized, analysis);
        ChatAnalysisResult analysisWithAnomalies = analysis.withAnomalies(anomalies);

        List<ChatPaymentContext.MonthlyTotal> byMonth = analysisWithAnomalies.monthlyTotals().stream()
                .map(month -> new ChatPaymentContext.MonthlyTotal(
                        month.month(),
                        month.amount(),
                        month.count()))
                .toList();

        List<ChatPaymentContext.CategoryTotal> byCategory = analysisWithAnomalies.categories().stream()
                .map(category -> new ChatPaymentContext.CategoryTotal(
                        category.categoryId(),
                        category.categoryName(),
                        category.amount(),
                        category.count(),
                        category.percent()))
                .toList();

        ChatPaymentContext.Summary summary = new ChatPaymentContext.Summary(
                analysisWithAnomalies.totalPaymentAmount(),
                analysisWithAnomalies.totalPaymentCount(),
                byMonth,
                byCategory
        );

        return new ChatPaymentContext(
                new ChatPaymentContext.PeriodInfo(period.description(), period.startDate(), period.endDate()),
                true,
                normalized,
                summary,
                analysisWithAnomalies
        );
    }

    private ChatPeriod toPreviousSameLengthPeriod(ChatPeriod period) {
        long days = ChronoUnit.DAYS.between(period.startDate(), period.endDate()) + 1;
        long normalizedDays = Math.max(1L, days);
        return new ChatPeriod(
                period.startDate().minusDays(normalizedDays),
                period.startDate().minusDays(1),
                "직전 동기간"
        );
    }

    private ChatPaymentContext.PaymentTransaction toPaymentTransaction(Transaction tx) {
        String categoryId = normalizeCategoryId(tx.getCategoryId());
        return new ChatPaymentContext.PaymentTransaction(
                tx.getTransactionUniqueNo(),
                tx.getTransactionDate(),
                tx.getTransactionTime(),
                tx.getAmount(),
                tx.getMerchantName(),
                categoryId,
                categoryNameResolver.resolveName(categoryId),
                tx.getSourceType().name(),
                tx.getTransactionType()
        );
    }

    private String normalizeCategoryId(String raw) {
        return (raw == null || raw.isBlank()) ? NONE_CATEGORY_ID : raw;
    }
}

