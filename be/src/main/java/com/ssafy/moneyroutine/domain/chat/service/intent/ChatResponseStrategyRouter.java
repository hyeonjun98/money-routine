package com.ssafy.moneyroutine.domain.chat.service.intent;

import java.util.List;

import com.ssafy.moneyroutine.domain.chat.entity.ChatIntent;
import com.ssafy.moneyroutine.domain.chat.entity.ChatIntentType;
import com.ssafy.moneyroutine.domain.chat.entity.ChatPaymentContext;
import com.ssafy.moneyroutine.domain.chat.entity.ChatResponseStrategyInput;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ChatResponseStrategyRouter {

    private final List<ChatResponseStrategy> strategies;

    public String respond(ChatIntent intent, ChatPaymentContext context, String userMessage) {
        if (!context.dataAvailable()) {
            return String.format("'%s' 기간에는 조회 가능한 결제 데이터가 없어 분석할 수 없습니다.",
                    context.period().description());
        }

        ChatIntentType intentType = intent == null || intent.type() == null
                ? ChatIntentType.ADVICE : intent.type();

        ChatResponseStrategy strategy = strategies.stream()
                .filter(candidate -> candidate.supports() == intentType)
                .findFirst()
                .orElseGet(this::getFallbackStrategy);

        return strategy.respond(new ChatResponseStrategyInput(intent, context, userMessage));
    }

    private ChatResponseStrategy getFallbackStrategy() {
        return strategies.stream()
                .filter(candidate -> candidate.supports() == ChatIntentType.ADVICE)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("ADVICE strategy must be configured"));
    }
}
