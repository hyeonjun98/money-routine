package com.ssafy.moneyroutine.domain.chat.service.intent;

import com.ssafy.moneyroutine.domain.chat.entity.ChatAnalysisResult;

import java.util.List;
import java.util.stream.Collectors;

public final class ChatResponseTextFormatter {

    private ChatResponseTextFormatter() {
    }

    public static String formatMonthlyLines(List<ChatAnalysisResult.MonthlySpending> monthly, int limit) {
        return monthly.stream()
                .limit(Math.max(1, limit))
                .map(item -> String.format("%s %,d원(%d건)", item.month(), item.amount(), item.count()))
                .collect(Collectors.joining(", "));
    }

    public static String formatCategoryLines(List<ChatAnalysisResult.CategorySpending> categories, int limit) {
        return categories.stream()
                .limit(Math.max(1, limit))
                .map(item -> String.format("%s %,d원(%.1f%%)", item.categoryName(), item.amount(), item.percent()))
                .collect(Collectors.joining(", "));
    }
}
