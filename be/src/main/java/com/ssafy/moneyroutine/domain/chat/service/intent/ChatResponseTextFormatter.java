package com.ssafy.moneyroutine.domain.chat.service.intent;

import com.ssafy.moneyroutine.domain.chat.entity.ChatAnalysisResult;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ChatResponseTextFormatter {

    private static final Pattern ISO_DATE_PATTERN = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");
    private static final Pattern ISO_YEAR_MONTH_PATTERN = Pattern.compile("\\d{4}-\\d{2}");

    private ChatResponseTextFormatter() {
    }

    public static String formatMonthlyLines(List<ChatAnalysisResult.MonthlySpending> monthly, int limit) {
        return monthly.stream()
                .limit(Math.max(1, limit))
                .map(item -> String.format("%s %,d원(%d건)", formatUnitLabel(item.month()), item.amount(), item.count()))
                .collect(Collectors.joining(", "));
    }

    public static String formatCategoryLines(List<ChatAnalysisResult.CategorySpending> categories, int limit) {
        return categories.stream()
                .limit(Math.max(1, limit))
                .map(item -> String.format("%s %,d원(%.1f%%)", item.categoryName(), item.amount(), item.percent()))
                .collect(Collectors.joining(", "));
    }

    public static String formatUnitLabel(String rawUnit) {
        if (rawUnit == null || rawUnit.isBlank()) {
            return "";
        }
        String unit = rawUnit.trim();
        if (ISO_DATE_PATTERN.matcher(unit).matches()) {
            try {
                LocalDate date = LocalDate.parse(unit);
                return String.format("%d년 %02d월 %02d일",
                        date.getYear(), date.getMonthValue(), date.getDayOfMonth());
            } catch (Exception ignored) {
                return unit;
            }
        }
        if (ISO_YEAR_MONTH_PATTERN.matcher(unit).matches()) {
            try {
                YearMonth ym = YearMonth.parse(unit);
                return String.format("%d년 %02d월", ym.getYear(), ym.getMonthValue());
            } catch (Exception ignored) {
                return unit;
            }
        }
        return unit;
    }

    public static String formatPeriodDescription(String description) {
        if (description == null || description.isBlank()) {
            return "";
        }

        Matcher dateMatcher = ISO_DATE_PATTERN.matcher(description);
        StringBuffer dateBuffer = new StringBuffer();
        while (dateMatcher.find()) {
            dateMatcher.appendReplacement(
                    dateBuffer,
                    Matcher.quoteReplacement(formatUnitLabel(dateMatcher.group()))
            );
        }
        dateMatcher.appendTail(dateBuffer);

        Matcher ymMatcher = ISO_YEAR_MONTH_PATTERN.matcher(dateBuffer.toString());
        StringBuffer ymBuffer = new StringBuffer();
        while (ymMatcher.find()) {
            String token = ymMatcher.group();
            if (token.length() == 7) {
                ymMatcher.appendReplacement(
                        ymBuffer,
                        Matcher.quoteReplacement(formatUnitLabel(token))
                );
            }
        }
        ymMatcher.appendTail(ymBuffer);
        return ymBuffer.toString();
    }
}
