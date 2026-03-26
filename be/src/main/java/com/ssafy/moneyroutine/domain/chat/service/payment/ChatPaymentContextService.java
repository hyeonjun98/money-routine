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
        List<ChatPaymentContext.PaymentTransaction> normalized = transactionRepository
                .findAllByMemberIdAndTransactionDateBetweenOrderByTransactionDateDescTransactionTimeDesc(
                        memberId, period.startDate(), period.endDate())
                .stream()
                .filter(this::isSpendingTransaction)
                .map(this::toPaymentTransaction)
                .toList();

        if (normalized.isEmpty()) {
            return ChatPaymentContext.empty(period);
        }

        ChatAnalysisResult analysis = chatAnalysisEngine.analyze(
                normalized,
                period.startDate(),
                period.endDate()
        );

        ChatPeriod previousPeriod = toPreviousSameLengthPeriod(period);
        List<ChatPaymentContext.PaymentTransaction> previousNormalized = transactionRepository
                .findAllByMemberIdAndTransactionDateBetweenOrderByTransactionDateDescTransactionTimeDesc(
                        memberId, previousPeriod.startDate(), previousPeriod.endDate())
                .stream()
                .filter(this::isSpendingTransaction)
                .map(this::toPaymentTransaction)
                .toList();

        ChatAnalysisResult.PeriodComparison periodComparison =
                buildPeriodComparison(analysis, previousNormalized);
        ChatAnalysisResult analysisWithComparison = analysis.withPeriodComparison(periodComparison);

        List<ChatAnalysisResult.AnomalyPattern> anomalies =
                chatAnomalyDetectionEngine.detect(normalized, previousNormalized, analysisWithComparison);
        ChatAnalysisResult analysisWithAnomalies = analysisWithComparison.withAnomalies(anomalies);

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

    private boolean isSpendingTransaction(Transaction tx) {
        if (tx == null || tx.getSourceType() == null) {
            return false;
        }

        if (tx.getSourceType() == SourceType.CARD) {
            return true;
        }

        if (tx.getSourceType() != SourceType.ACCOUNT) {
            return false;
        }

        String txType = tx.getTransactionType();
        if (txType == null || txType.isBlank()) {
            return false;
        }

        String normalizedType = txType.toLowerCase();
        return normalizedType.contains("출금") || normalizedType.contains("withdraw");
    }

    private ChatAnalysisResult.PeriodComparison buildPeriodComparison(
            ChatAnalysisResult currentAnalysis,
            List<ChatPaymentContext.PaymentTransaction> previousTransactions
    ) {
        long currentAmount = currentAnalysis.totalPaymentAmount();
        int currentCount = currentAnalysis.totalPaymentCount();

        List<ChatPaymentContext.PaymentTransaction> previous = previousTransactions == null
                ? List.of() : previousTransactions;
        long previousAmount = previous.stream()
                .mapToLong(ChatPaymentContext.PaymentTransaction::amount)
                .sum();
        int previousCount = previous.size();

        double changeRate;
        if (previousAmount == 0L) {
            changeRate = currentAmount == 0L ? 0.0 : 100.0;
        } else {
            changeRate = roundOneDecimal(
                    ((double) (currentAmount - previousAmount) / previousAmount) * 100.0
            );
        }

        return new ChatAnalysisResult.PeriodComparison(
                currentAmount,
                currentCount,
                previousAmount,
                previousCount,
                changeRate
        );
    }

    private double roundOneDecimal(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}

