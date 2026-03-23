package com.ssafy.moneyroutine.domain.chat.service.response;

import java.util.Comparator;
import java.util.List;

import com.ssafy.moneyroutine.domain.chat.entity.ChatAnalysisResult;
import com.ssafy.moneyroutine.domain.chat.entity.ChatIntentType;
import com.ssafy.moneyroutine.domain.chat.entity.ChatPaymentContext;
import com.ssafy.moneyroutine.domain.chat.entity.ChatResponseStrategyInput;
import com.ssafy.moneyroutine.domain.chat.service.intent.ChatResponseStrategy;
import org.springframework.stereotype.Component;

@Component
public class TrendIntentResponseStrategy implements ChatResponseStrategy {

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
                    weeklyPeak.unit(), weeklyPeak.amount(), weeklyPeak.count()));
        }
        if (dailyPeak != null) {
            response.append(String.format(" 일간 최고 지출은 %s(%,d원, %d건)입니다.",
                    dailyPeak.unit(), dailyPeak.amount(), dailyPeak.count()));
        }
        return response.toString();
    }

    private String summarizeMonthlyTrend(List<ChatAnalysisResult.TrendPoint> monthly) {
        if (monthly.isEmpty()) {
            return "월 단위 추이 데이터가 없습니다.";
        }
        if (monthly.size() == 1) {
            ChatAnalysisResult.TrendPoint point = monthly.get(0);
            return String.format("월 추이는 %s 한 달 데이터만 있으며 %,d원(%d건)입니다.",
                    point.unit(), point.amount(), point.count());
        }

        ChatAnalysisResult.TrendPoint first = monthly.get(0);
        ChatAnalysisResult.TrendPoint last = monthly.get(monthly.size() - 1);
        String direction = last.amount() > first.amount() ? "증가" : last.amount() < first.amount() ? "감소" : "유지";
        double changeRate = first.amount() == 0L
                ? 0.0
                : ((double) (last.amount() - first.amount()) / first.amount()) * 100.0;

        return String.format("월 추이는 %s(%,d원)에서 %s(%,d원)로 %s했습니다. 변화율은 %.1f%%입니다.",
                first.unit(),
                first.amount(),
                last.unit(),
                last.amount(),
                direction,
                changeRate);
    }
}
