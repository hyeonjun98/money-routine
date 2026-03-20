package com.ssafy.moneyroutine.domain.chat.service;

import com.ssafy.moneyroutine.domain.transaction.entity.SourceType;
import com.ssafy.moneyroutine.domain.transaction.entity.Transaction;
import com.ssafy.moneyroutine.domain.transaction.repository.TransactionRepository;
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

        ChatAnalysisResult analysis = chatAnalysisEngine.analyze(normalized);

        List<ChatPaymentContext.MonthlyTotal> byMonth = analysis.monthlyTotals().stream()
                .map(month -> new ChatPaymentContext.MonthlyTotal(
                        month.month(),
                        month.amount(),
                        month.count()))
                .toList();

        List<ChatPaymentContext.CategoryTotal> byCategory = analysis.categories().stream()
                .map(category -> new ChatPaymentContext.CategoryTotal(
                        category.categoryId(),
                        category.categoryName(),
                        category.amount(),
                        category.count(),
                        category.percent()))
                .toList();

        ChatPaymentContext.Summary summary = new ChatPaymentContext.Summary(
                analysis.totalPaymentAmount(),
                analysis.totalPaymentCount(),
                byMonth,
                byCategory
        );

        return new ChatPaymentContext(
                new ChatPaymentContext.PeriodInfo(period.description(), period.startDate(), period.endDate()),
                true,
                normalized,
                summary,
                analysis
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

