package com.ssafy.moneyroutine.domain.chat.service.response;

import com.ssafy.moneyroutine.domain.chat.entity.ChatIntentType;
import com.ssafy.moneyroutine.domain.chat.entity.ChatResponseStrategyInput;
import com.ssafy.moneyroutine.domain.chat.service.intent.ChatResponseStrategy;
import org.springframework.stereotype.Component;

/*
* 메인 기능 외 의도 분석 3 : 타 도메인 질문
* 사용자가 챗봇을 다른 의도로 쓰려 하는 경우 이를 제지하고 소비 패턴 분석 관련 질문으로 유도
* */
@Component
public class OutOfDomainIntentResponseStrategy implements ChatResponseStrategy {

    @Override
    public ChatIntentType supports() {
        return ChatIntentType.OUT_OF_DOMAIN;
    }

    @Override
    public String respond(ChatResponseStrategyInput input) {
        return "죄송하지만 스포츠, 날씨, 뉴스 같은 다른 도메인 질문에는 답변하지 않습니다. "
                + "저는 소비 패턴 분석에 특화된 챗봇입니다. "
                + "결제 내역 기준으로 총 지출, 월별 추이, 카테고리 분석, 과소비 점검을 도와드릴 수 있어요. "
                + "예를 들어 '이번 달 교통비 얼마 썼어?'처럼 질문해 주세요.";
    }
}
