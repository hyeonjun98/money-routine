package com.ssafy.moneyroutine.domain.chat.service.response;

import java.util.List;
import java.util.stream.Collectors;

import com.ssafy.moneyroutine.domain.chat.entity.ChatAnalysisResult;
import com.ssafy.moneyroutine.domain.chat.entity.ChatIntentType;
import com.ssafy.moneyroutine.domain.chat.entity.ChatResponseStrategyInput;
import com.ssafy.moneyroutine.domain.chat.service.intent.ChatResponseStrategy;
import org.springframework.stereotype.Component;

@Component
public class OverspendingIntentResponseStrategy implements ChatResponseStrategy {

    @Override
    public ChatIntentType supports() {
        return ChatIntentType.OVERSPENDING;
    }

    @Override
    public String respond(ChatResponseStrategyInput input) {
        List<ChatAnalysisResult.AnomalyPattern> anomalies = input.context().analysis().anomalies();
        if (anomalies == null || anomalies.isEmpty()) {
            return "현재 계산 기준으로 과소비/이상 패턴은 감지되지 않았습니다.";
        }

        String details = anomalies.stream()
                .map(pattern -> String.format("%s(%s): %s",
                        pattern.title(),
                        pattern.severity(),
                        pattern.description()))
                .collect(Collectors.joining(" "));

        return String.format("이상 패턴 %d건이 감지되었습니다. %s", anomalies.size(), details);
    }
}
