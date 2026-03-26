package com.ssafy.moneyroutine.domain.chat.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.moneyroutine.domain.chat.dto.request.ChatRequestDto;
import com.ssafy.moneyroutine.domain.chat.dto.response.ChatResponseDto;
import com.ssafy.moneyroutine.domain.chat.service.intent.ChatIntentClassifier;
import com.ssafy.moneyroutine.domain.chat.service.intent.ChatResponseStrategy;
import com.ssafy.moneyroutine.domain.chat.service.intent.ChatResponseStrategyRouter;
import com.ssafy.moneyroutine.domain.chat.service.llm.ChatLlmResponseService;
import com.ssafy.moneyroutine.domain.chat.service.payment.ChatPaymentContextJsonBuilder;
import com.ssafy.moneyroutine.domain.chat.service.payment.ChatPaymentContextService;
import com.ssafy.moneyroutine.domain.chat.service.period.ChatPeriodInterpreter;
import com.ssafy.moneyroutine.domain.chat.service.response.AdviceIntentResponseStrategy;
import com.ssafy.moneyroutine.domain.chat.service.response.BotIntroIntentResponseStrategy;
import com.ssafy.moneyroutine.domain.chat.service.response.CategoryIntentResponseStrategy;
import com.ssafy.moneyroutine.domain.chat.service.response.MonthlyIntentResponseStrategy;
import com.ssafy.moneyroutine.domain.chat.service.response.OutOfDomainIntentResponseStrategy;
import com.ssafy.moneyroutine.domain.chat.service.response.OverspendingIntentResponseStrategy;
import com.ssafy.moneyroutine.domain.chat.service.response.SmallTalkIntentResponseStrategy;
import com.ssafy.moneyroutine.domain.chat.service.response.TotalIntentResponseStrategy;
import com.ssafy.moneyroutine.domain.chat.service.response.TrendIntentResponseStrategy;
import com.ssafy.moneyroutine.domain.member.entity.Member;
import com.ssafy.moneyroutine.domain.member.repository.MemberRepository;
import com.ssafy.moneyroutine.global.gms.GmsApiClient;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class ChatScenarioPlaybackTest {

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private ChatPaymentContextService chatPaymentContextService;

    @Mock
    private GmsApiClient gmsApiClient;

    private ChatService chatService;

    @BeforeEach
    void setUp() {
        ChatPeriodInterpreter chatPeriodInterpreter = new ChatPeriodInterpreter();
        ChatIntentClassifier chatIntentClassifier = new ChatIntentClassifier();

        List<ChatResponseStrategy> strategies = List.of(
                new SmallTalkIntentResponseStrategy(),
                new BotIntroIntentResponseStrategy(),
                new OutOfDomainIntentResponseStrategy(),
                new TotalIntentResponseStrategy(),
                new MonthlyIntentResponseStrategy(),
                new TrendIntentResponseStrategy(),
                new CategoryIntentResponseStrategy(),
                new OverspendingIntentResponseStrategy(),
                new AdviceIntentResponseStrategy()
        );
        ChatResponseStrategyRouter router = new ChatResponseStrategyRouter(strategies);
        ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();
        ChatPaymentContextJsonBuilder jsonBuilder = new ChatPaymentContextJsonBuilder(objectMapper);
        ChatLlmResponseService llmResponseService = new ChatLlmResponseService(gmsApiClient, jsonBuilder);

        chatService = new ChatService(
                memberRepository,
                chatPeriodInterpreter,
                chatPaymentContextService,
                chatIntentClassifier,
                router,
                llmResponseService
        );

        given(memberRepository.findById(1L)).willReturn(Optional.of(member(1L)));
    }

    @Test
    void playback_requestedScenarios() {
        List<String> inputs = List.of(
                "\uB124\uAC00 \uBB50\uD558\uB294 \uC9C0 \uB9D0\uD574\uC918.",
                "Redis\uC5D0 \uB300\uD574 \uC124\uBA85\uD574\uC904\uB798?",
                "\uACE0\uB9C8\uC6CC!"
        );

        for (String input : inputs) {
            ChatResponseDto response = chatService.chat(1L, new ChatRequestDto(input));
            assertThat(response.reply()).isNotBlank();
            System.out.println("SCENARIO_INPUT: " + input);
            System.out.println("SCENARIO_REPLY: " + response.reply());
        }
    }

    private Member member(Long id) {
        Member member = Member.builder()
                .email("tester@ssafy.com")
                .password("pw")
                .nickname("tester")
                .build();
        ReflectionTestUtils.setField(member, "id", id);
        return member;
    }
}
