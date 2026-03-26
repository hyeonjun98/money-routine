package com.ssafy.moneyroutine.domain.chat.service.response;

import java.util.Comparator;
import java.util.List;

import com.ssafy.moneyroutine.domain.chat.entity.ChatAnalysisResult;
import com.ssafy.moneyroutine.domain.chat.entity.ChatIntentType;
import com.ssafy.moneyroutine.domain.chat.entity.ChatPaymentContext;
import com.ssafy.moneyroutine.domain.chat.entity.ChatResponseStrategyInput;
import com.ssafy.moneyroutine.domain.chat.service.intent.ChatResponseStrategy;
import com.ssafy.moneyroutine.domain.chat.service.intent.ChatResponseTextFormatter;
import org.springframework.stereotype.Component;

@Component
public class MonthlyIntentResponseStrategy implements ChatResponseStrategy {

    @Override
    public ChatIntentType supports() {
        return ChatIntentType.MONTHLY;
    }

    @Override
    public String respond(ChatResponseStrategyInput input) {
        ChatPaymentContext context = input.context();
        List<ChatAnalysisResult.MonthlySpending> monthly = context.analysis().monthlyTotals();

        if (monthly.isEmpty()) {
            return "월별 집계 데이터가 없어 비교할 수 없습니다.";
        }

        String monthlySummary = ChatResponseTextFormatter.formatMonthlyLines(monthly, 6);
        ChatAnalysisResult.MonthlySpending peak = monthly.stream()
                .max(Comparator.comparingLong(ChatAnalysisResult.MonthlySpending::amount))
                .orElse(monthly.get(0));

        String periodText = ChatResponseTextFormatter.formatPeriodDescription(context.period().description());
        String peakMonth = ChatResponseTextFormatter.formatUnitLabel(peak.month());

        return String.format(
                "%s 기간 월별 결제는 %s 입니다. 가장 지출이 큰 달은 %s(%,d원, %d건)입니다.",
                periodText,
                monthlySummary,
                peakMonth,
                peak.amount(),
                peak.count()
        );
    }
}
