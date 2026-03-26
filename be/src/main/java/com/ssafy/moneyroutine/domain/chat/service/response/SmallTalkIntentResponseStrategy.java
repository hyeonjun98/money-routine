package com.ssafy.moneyroutine.domain.chat.service.response;

import com.ssafy.moneyroutine.domain.chat.entity.ChatIntentType;
import com.ssafy.moneyroutine.domain.chat.entity.ChatResponseStrategyInput;
import com.ssafy.moneyroutine.domain.chat.service.intent.ChatResponseStrategy;
import org.springframework.stereotype.Component;

/*
* 메인 기능 외 의도 분석 1 : 잡담
* 인사, 감사 표현 등 단순한 스몰 토크에 대한 대응
* 현재 감사 표현, 인사에 대해서만 구현된 상태. 확장 요구됨
* */
@Component
public class SmallTalkIntentResponseStrategy implements ChatResponseStrategy {

    @Override
    public ChatIntentType supports() {
        return ChatIntentType.SMALLTALK;
    }

    @Override
    public String respond(ChatResponseStrategyInput input) {
        String message = input.userMessage() == null ? "" : input.userMessage().toLowerCase();

        if (containsAny(message, "고마워", "감사", "thanks", "thank you")) {
            return "도움이 되었다니 다행입니다. 소비 분석이 필요하면 언제든 질문해 주세요.";
        }
        if (containsAny(message, "잘가", "안녕히", "bye")) {
            return "네, 필요할 때 다시 불러 주세요.";
        }

        return "안녕하세요. 저는 소비 패턴 분석 챗봇입니다. 지출 분석이나 소비 습관 조언이 필요하면 질문해 주세요.";
    }

    private boolean containsAny(String text, String... keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }
}
