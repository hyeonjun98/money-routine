package com.ssafy.moneyroutine.domain.chat.service;

import com.ssafy.moneyroutine.domain.transaction.entity.SourceType;
import com.ssafy.moneyroutine.domain.transaction.entity.Transaction;
import com.ssafy.moneyroutine.domain.transaction.repository.TransactionRepository;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ChatPaymentContextService {

    private static final String NONE_CATEGORY_ID = "NONE";

    private final TransactionRepository transactionRepository;
    private final ChatCategoryNameResolver categoryNameResolver;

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

        Map<YearMonth, AmountCounter> monthly = new TreeMap<>();
        Map<String, AmountCounter> category = new LinkedHashMap<>();
        long totalAmount = 0L;

        for (Transaction tx : payments) {
            totalAmount += tx.getAmount();

            YearMonth ym = YearMonth.from(tx.getTransactionDate());
            monthly.computeIfAbsent(ym, ignored -> new AmountCounter()).add(tx.getAmount());

            String categoryId = normalizeCategoryId(tx.getCategoryId());
            category.computeIfAbsent(categoryId, ignored -> new AmountCounter()).add(tx.getAmount());
        }

        List<ChatPaymentContext.MonthlyTotal> byMonth = monthly.entrySet().stream()
                .map(entry -> new ChatPaymentContext.MonthlyTotal(
                        formatYearMonth(entry.getKey()),
                        entry.getValue().amount(),
                        entry.getValue().count()))
                .toList();

        long base = totalAmount;
        List<ChatPaymentContext.CategoryTotal> byCategory = category.entrySet().stream()
                .map(entry -> toCategoryTotal(entry.getKey(), entry.getValue(), base))
                .sorted(Comparator.comparingLong(ChatPaymentContext.CategoryTotal::amount).reversed())
                .toList();

        ChatPaymentContext.Summary summary = new ChatPaymentContext.Summary(
                totalAmount,
                payments.size(),
                byMonth,
                byCategory
        );

        return new ChatPaymentContext(
                new ChatPaymentContext.PeriodInfo(period.description(), period.startDate(), period.endDate()),
                true,
                normalized,
                summary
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

    private ChatPaymentContext.CategoryTotal toCategoryTotal(String categoryId, AmountCounter counter, long totalAmount) {
        double percent = totalAmount == 0
                ? 0.0
                : Math.round((double) counter.amount() / totalAmount * 1000.0) / 10.0;
        return new ChatPaymentContext.CategoryTotal(
                categoryId,
                categoryNameResolver.resolveName(categoryId),
                counter.amount(),
                counter.count(),
                percent
        );
    }

    private String normalizeCategoryId(String raw) {
        return (raw == null || raw.isBlank()) ? NONE_CATEGORY_ID : raw;
    }

    private String formatYearMonth(YearMonth ym) {
        return String.format("%04d-%02d", ym.getYear(), ym.getMonthValue());
    }

    private static class AmountCounter {
        private long amount;
        private int count;

        void add(long value) {
            this.amount += value;
            this.count++;
        }

        long amount() {
            return amount;
        }

        int count() {
            return count;
        }
    }
}

