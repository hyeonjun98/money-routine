package com.ssafy.moneyroutine.domain.chat.service.response;

import com.ssafy.moneyroutine.domain.chat.entity.ChatAnalysisResult;
import com.ssafy.moneyroutine.domain.chat.entity.ChatIntentType;
import com.ssafy.moneyroutine.domain.chat.entity.ChatPaymentContext;
import com.ssafy.moneyroutine.domain.chat.entity.ChatResponseStrategyInput;
import com.ssafy.moneyroutine.domain.chat.service.intent.ChatResponseStrategy;
import org.springframework.stereotype.Component;

@Component
public class TotalIntentResponseStrategy implements ChatResponseStrategy {

    @Override
    public ChatIntentType supports() {
        return ChatIntentType.TOTAL;
    }

    @Override
    public String respond(ChatResponseStrategyInput input) {
        ChatPaymentContext context = input.context();
        ChatAnalysisResult analysis = context.analysis();

        StringBuilder response = new StringBuilder();
        response.append(String.format("%s 기준 총 결제액은 %,d원이고, 결제 건수는 %d건입니다.",
                context.period().description(),
                analysis.totalPaymentAmount(),
                analysis.totalPaymentCount()));

        if (analysis.topCategory() != null) {
            response.append(String.format(" 가장 큰 비중은 '%s'로 %,d원(%.1f%%)입니다.",
                    analysis.topCategory().categoryName(),
                    analysis.topCategory().amount(),
                    analysis.topCategory().percent()));
        }

        return response.toString();
    }
}
