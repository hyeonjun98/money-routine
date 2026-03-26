package com.ssafy.moneyroutine.domain.chat.service.analysis;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.IsoFields;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.ssafy.moneyroutine.domain.chat.entity.ChatPaymentContext;
import com.ssafy.moneyroutine.domain.chat.entity.ChatAnalysisResult;
import org.springframework.stereotype.Component;

@Component
public class ChatAnalysisEngine {

    public ChatAnalysisResult analyze(List<ChatPaymentContext.PaymentTransaction> transactions) {
        return analyze(transactions, null, null);
    }

    public ChatAnalysisResult analyze(
            List<ChatPaymentContext.PaymentTransaction> transactions,
            LocalDate startDate,
            LocalDate endDate
    ) {
        if (transactions == null || transactions.isEmpty()) {
            return ChatAnalysisResult.empty();
        }

        long totalAmount = 0L;
        int totalCount = transactions.size();

        Map<YearMonth, AmountCounter> monthly = initializeMonthlyBuckets(startDate, endDate);
        Map<WeekKey, AmountCounter> weekly = new TreeMap<>();
        Map<LocalDate, AmountCounter> daily = new TreeMap<>();
        Map<CategoryKey, AmountCounter> category = new LinkedHashMap<>();

        for (ChatPaymentContext.PaymentTransaction tx : transactions) {
            long amount = tx.amount();
            totalAmount += amount;

            LocalDate date = tx.transactionDate();
            monthly.computeIfAbsent(YearMonth.from(date), ignored -> new AmountCounter()).add(amount);
            weekly.computeIfAbsent(WeekKey.from(date), ignored -> new AmountCounter()).add(amount);
            daily.computeIfAbsent(date, ignored -> new AmountCounter()).add(amount);

            CategoryKey categoryKey = new CategoryKey(tx.categoryId(), tx.categoryName());
            category.computeIfAbsent(categoryKey, ignored -> new AmountCounter()).add(amount);
        }

        List<ChatAnalysisResult.MonthlySpending> monthlyTotals = monthly.entrySet().stream()
                .map(entry -> new ChatAnalysisResult.MonthlySpending(
                        formatYearMonth(entry.getKey()),
                        entry.getValue().amount(),
                        entry.getValue().count()))
                .toList();

        List<ChatAnalysisResult.TrendPoint> monthlyTrend = monthly.entrySet().stream()
                .map(entry -> new ChatAnalysisResult.TrendPoint(
                        formatYearMonth(entry.getKey()),
                        entry.getValue().amount(),
                        entry.getValue().count()))
                .toList();

        List<ChatAnalysisResult.TrendPoint> weeklyTrend = weekly.entrySet().stream()
                .map(entry -> new ChatAnalysisResult.TrendPoint(
                        entry.getKey().asLabel(),
                        entry.getValue().amount(),
                        entry.getValue().count()))
                .toList();

        List<ChatAnalysisResult.TrendPoint> dailyTrend = daily.entrySet().stream()
                .map(entry -> new ChatAnalysisResult.TrendPoint(
                        entry.getKey().toString(),
                        entry.getValue().amount(),
                        entry.getValue().count()))
                .toList();

        long base = totalAmount;
        List<ChatAnalysisResult.CategorySpending> categories = category.entrySet().stream()
                .map(entry -> toCategorySpending(entry.getKey(), entry.getValue(), base))
                .sorted(Comparator.comparingLong(ChatAnalysisResult.CategorySpending::amount).reversed())
                .toList();

        ChatAnalysisResult.CategorySpending topCategory = categories.isEmpty() ? null : categories.get(0);

        return new ChatAnalysisResult(
                totalAmount,
                totalCount,
                monthlyTotals,
                new ChatAnalysisResult.Trend(monthlyTrend, weeklyTrend, dailyTrend),
                categories,
                topCategory,
                List.of(),
                null
        );
    }

    private Map<YearMonth, AmountCounter> initializeMonthlyBuckets(LocalDate startDate, LocalDate endDate) {
        Map<YearMonth, AmountCounter> buckets = new TreeMap<>();
        if (startDate == null || endDate == null || startDate.isAfter(endDate)) {
            return buckets;
        }

        YearMonth cursor = YearMonth.from(startDate);
        YearMonth end = YearMonth.from(endDate);
        while (!cursor.isAfter(end)) {
            buckets.put(cursor, new AmountCounter());
            cursor = cursor.plusMonths(1);
        }
        return buckets;
    }

    private ChatAnalysisResult.CategorySpending toCategorySpending(CategoryKey key, AmountCounter counter, long totalAmount) {
        double percent = totalAmount == 0
                ? 0.0
                : Math.round((double) counter.amount() / totalAmount * 1000.0) / 10.0;
        return new ChatAnalysisResult.CategorySpending(
                key.categoryId(),
                key.categoryName(),
                counter.amount(),
                counter.count(),
                percent
        );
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

    private record CategoryKey(
            String categoryId,
            String categoryName
    ) {
    }

    private record WeekKey(
            int weekBasedYear,
            int week
    ) implements Comparable<WeekKey> {

        static WeekKey from(LocalDate date) {
            LocalDate normalized = date.with(DayOfWeek.MONDAY);
            return new WeekKey(
                    normalized.get(IsoFields.WEEK_BASED_YEAR),
                    normalized.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)
            );
        }

        String asLabel() {
            return String.format("%04d-W%02d", weekBasedYear, week);
        }

        @Override
        public int compareTo(WeekKey other) {
            int byYear = Integer.compare(this.weekBasedYear, other.weekBasedYear);
            if (byYear != 0) {
                return byYear;
            }
            return Integer.compare(this.week, other.week);
        }
    }
}
