package com.ssafy.moneyroutine.domain.chat.service.response;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.ssafy.moneyroutine.domain.chat.entity.ChatAnalysisResult;
import com.ssafy.moneyroutine.domain.chat.entity.ChatIntentType;
import com.ssafy.moneyroutine.domain.chat.entity.ChatResponseStrategyInput;
import com.ssafy.moneyroutine.domain.chat.service.intent.ChatResponseStrategy;
import org.springframework.stereotype.Component;

@Component
public class AdviceIntentResponseStrategy implements ChatResponseStrategy {

    @Override
    public ChatIntentType supports() {
        return ChatIntentType.ADVICE;
    }

    @Override
    public String respond(ChatResponseStrategyInput input) {
        ChatAnalysisResult analysis = input.context().analysis();
        List<ChatAnalysisResult.AnomalyPattern> anomalies = analysis.anomalies();

        List<String> tips = new ArrayList<>();
        if (containsType(anomalies, "SURGE")) {
            tips.add("직전 동기간 대비 급증 신호가 있어 주간 예산 상한을 먼저 설정해보세요.");
        }
        if (containsType(anomalies, "SINGLE_OUTLIER")) {
            tips.add("고액 결제는 24시간 보류 후 재결정하는 규칙을 적용해보세요.");
        }
        if (containsType(anomalies, "CATEGORY_BIAS") && analysis.topCategory() != null) {
            tips.add(String.format("'%s' 카테고리에 월 예산 캡을 두면 편중 완화에 도움이 됩니다.",
                    analysis.topCategory().categoryName()));
        }

        if (tips.isEmpty()) {
            tips.add("현재 지출 패턴이 비교적 안정적이니, 다음 달에도 같은 기준으로 모니터링해보세요.");
            if (analysis.topCategory() != null) {
                tips.add(String.format("최다 지출 카테고리 '%s'에 소액 예산 한도를 추가하면 관리가 더 쉬워집니다.",
                        analysis.topCategory().categoryName()));
            }
        }

        String tipText = tips.stream().collect(Collectors.joining(" "));
        if (analysis.topCategory() == null) {
            return String.format("총 결제액은 %,d원(%d건)입니다. %s",
                    analysis.totalPaymentAmount(),
                    analysis.totalPaymentCount(),
                    tipText);
        }

        return String.format("총 결제액은 %,d원(%d건)이고, 최다 카테고리는 '%s'(%.1f%%)입니다. %s",
                analysis.totalPaymentAmount(),
                analysis.totalPaymentCount(),
                analysis.topCategory().categoryName(),
                analysis.topCategory().percent(),
                tipText);
    }

    private boolean containsType(List<ChatAnalysisResult.AnomalyPattern> anomalies, String type) {
        if (anomalies == null || anomalies.isEmpty()) {
            return false;
        }
        return anomalies.stream().anyMatch(anomaly -> type.equals(anomaly.type()));
    }
}
