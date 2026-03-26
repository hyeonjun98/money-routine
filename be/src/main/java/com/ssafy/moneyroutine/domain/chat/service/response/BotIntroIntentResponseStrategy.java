package com.ssafy.moneyroutine.domain.chat.service.response;

import com.ssafy.moneyroutine.domain.chat.entity.ChatIntentType;
import com.ssafy.moneyroutine.domain.chat.entity.ChatResponseStrategyInput;
import com.ssafy.moneyroutine.domain.chat.service.intent.ChatResponseStrategy;
import org.springframework.stereotype.Component;

/*
* 메인 기능 외 의도 분석 2 : 자기소개
* 사용자가 챗봇에게 자기소개를 요구하는 경우에 대한 매뉴얼
* 구체적으로 어떤 질문들을 하면 도움이 될 지 구체적인 예시를 몇 가지 적어둬야 할듯
* */
@Component
public class BotIntroIntentResponseStrategy implements ChatResponseStrategy {

    @Override
    public ChatIntentType supports() {
        return ChatIntentType.BOT_INTRO;
    }

    @Override
    public String respond(ChatResponseStrategyInput input) {
        return "저는 결제 데이터를 바탕으로 소비 패턴을 분석하는 챗봇입니다. "
                + "총 지출, 월별 추이, 카테고리 비중, 이상 패턴 분석과 소비 습관 조언을 도와드릴 수 있습니다. "
                + "예를 들어 '이번 달 총지출 얼마야?', '최근 3개월 소비 추이 보여줘', "
                + "'교통 카테고리 지출 비중 알려줘', '내 소비 습관 개선 조언해줘'처럼 질문해 주세요.";
    }
}
