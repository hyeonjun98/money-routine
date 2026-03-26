package com.ssafy.moneyroutine.domain.chat.service.response;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.WeekFields;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.ssafy.moneyroutine.domain.chat.entity.ChatAnalysisResult;
import com.ssafy.moneyroutine.domain.chat.entity.ChatIntentType;
import com.ssafy.moneyroutine.domain.chat.entity.ChatPaymentContext;
import com.ssafy.moneyroutine.domain.chat.entity.ChatResponseStrategyInput;
import com.ssafy.moneyroutine.domain.chat.service.intent.ChatResponseStrategy;
import com.ssafy.moneyroutine.domain.chat.service.intent.ChatResponseTextFormatter;
import org.springframework.stereotype.Component;

@Component
public class TrendIntentResponseStrategy implements ChatResponseStrategy {

    private static final Pattern WEEK_LABEL_PATTERN = Pattern.compile("(\\d{4})-W(\\d{2})");
    private static final DateTimeFormatter ISO_WEEK_DATE_FORMATTER = DateTimeFormatter.ISO_WEEK_DATE;

    @Override
    public ChatIntentType supports() {
        return ChatIntentType.TREND;
    }

    @Override
    public String respond(ChatResponseStrategyInput input) {
        ChatPaymentContext context = input.context();
        ChatAnalysisResult.Trend trend = context.analysis().trend();

        List<ChatAnalysisResult.TrendPoint> monthly = trend.monthly();
        String monthlyTrendSummary = summarizeMonthlyTrend(monthly);

        ChatAnalysisResult.TrendPoint weeklyPeak = trend.weekly().stream()
                .max(Comparator.comparingLong(ChatAnalysisResult.TrendPoint::amount))
                .orElse(null);

        ChatAnalysisResult.TrendPoint dailyPeak = trend.daily().stream()
                .max(Comparator.comparingLong(ChatAnalysisResult.TrendPoint::amount))
                .orElse(null);

        StringBuilder response = new StringBuilder(monthlyTrendSummary);
        if (weeklyPeak != null) {
            response.append(String.format(" 주간 최고 지출은 %s(%,d원, %d건)입니다.",
                    formatWeeklyUnit(weeklyPeak.unit()), weeklyPeak.amount(), weeklyPeak.count()));
        }
        if (dailyPeak != null) {
            response.append(String.format(" 일간 최고 지출은 %s(%,d원, %d건)입니다.",
                    ChatResponseTextFormatter.formatUnitLabel(dailyPeak.unit()), dailyPeak.amount(), dailyPeak.count()));
        }
        return response.toString();
    }

    private String summarizeMonthlyTrend(List<ChatAnalysisResult.TrendPoint> monthly) {
        if (monthly.isEmpty()) {
            return "월 단위 추이 데이터가 없습니다.";
        }

        String monthlyLines = formatMonthlyTrendLines(monthly, 12);
        if (monthly.size() == 1) {
            ChatAnalysisResult.TrendPoint point = monthly.get(0);
            return String.format("월별 추이는 %s입니다. 단일 월 기준으로 %s %,d원(%d건)입니다.",
                    monthlyLines,
                    ChatResponseTextFormatter.formatUnitLabel(point.unit()),
                    point.amount(),
                    point.count());
        }

        ChatAnalysisResult.TrendPoint first = monthly.get(0);
        ChatAnalysisResult.TrendPoint last = monthly.get(monthly.size() - 1);
        String direction = last.amount() > first.amount() ? "증가" : last.amount() < first.amount() ? "감소" : "유지";
        double changeRate = first.amount() == 0L
                ? 0.0
                : ((double) (last.amount() - first.amount()) / first.amount()) * 100.0;

        return String.format("월별 추이는 %s입니다. 전체적으로 %s(%,d원)에서 %s(%,d원)로 %s했습니다. 변화율은 %.1f%%입니다.",
                monthlyLines,
                ChatResponseTextFormatter.formatUnitLabel(first.unit()),
                first.amount(),
                ChatResponseTextFormatter.formatUnitLabel(last.unit()),
                last.amount(),
                direction,
                changeRate);
    }

    private String formatMonthlyTrendLines(List<ChatAnalysisResult.TrendPoint> monthly, int limit) {
        return monthly.stream()
                .limit(Math.max(1, limit))
                .map(point -> String.format("%s %,d원(%d건)",
                        ChatResponseTextFormatter.formatUnitLabel(point.unit()),
                        point.amount(),
                        point.count()))
                .collect(Collectors.joining(", "));
    }

    private String formatWeeklyUnit(String rawUnit) {
        if (rawUnit == null || rawUnit.isBlank()) {
            return "";
        }

        Matcher matcher = WEEK_LABEL_PATTERN.matcher(rawUnit.trim());
        if (!matcher.matches()) {
            return rawUnit;
        }

        int weekYear = Integer.parseInt(matcher.group(1));
        int week = Integer.parseInt(matcher.group(2));
        String isoWeekDate = String.format("%04d-W%02d-1", weekYear, week);

        try {
            LocalDate monday = LocalDate.parse(isoWeekDate, ISO_WEEK_DATE_FORMATTER);
            LocalDate sunday = monday.plusDays(6);
            int weekOfMonth = monday.get(WeekFields.of(Locale.KOREA).weekOfMonth());

            return String.format(
                    "%d년 %02d월 %d주차(%d월 %02d일~%d월 %02d일)",
                    monday.getYear(),
                    monday.getMonthValue(),
                    weekOfMonth,
                    monday.getMonthValue(),
                    monday.getDayOfMonth(),
                    sunday.getMonthValue(),
                    sunday.getDayOfMonth()
            );
        } catch (Exception ignored) {
            return rawUnit;
        }
    }
}
