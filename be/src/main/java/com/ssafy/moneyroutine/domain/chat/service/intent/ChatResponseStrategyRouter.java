package com.ssafy.moneyroutine.domain.chat.service.intent;

import com.ssafy.moneyroutine.domain.chat.entity.ChatIntent;
import com.ssafy.moneyroutine.domain.chat.entity.ChatIntentType;
import com.ssafy.moneyroutine.domain.chat.entity.ChatPaymentContext;
import com.ssafy.moneyroutine.domain.chat.entity.ChatResponseStrategyInput;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ChatResponseStrategyRouter {

    private final List<ChatResponseStrategy> strategies;

    public String respond(ChatIntent intent, ChatPaymentContext context, String userMessage) {
        // 사용자 의도 분석 결과
        // 의도 분석 실패시 타 도메인에 대한 질문으로 가정
        ChatIntentType intentType = intent == null || intent.type() == null
                ? ChatIntentType.OUT_OF_DOMAIN : intent.type();

        ChatResponseStrategy strategy = strategies.stream()
                .filter(candidate -> candidate.supports() == intentType)
                .findFirst()
                .orElseGet(this::getFallbackStrategy);

        return strategy.respond(new ChatResponseStrategyInput(intent, context, userMessage));
    }

    private ChatResponseStrategy getFallbackStrategy() {
        return strategies.stream()
                .filter(candidate -> candidate.supports() == ChatIntentType.OUT_OF_DOMAIN)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("OUT_OF_DOMAIN strategy must be configured"));
    }
}
