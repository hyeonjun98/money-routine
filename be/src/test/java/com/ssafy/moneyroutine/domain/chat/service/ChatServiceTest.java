package com.ssafy.moneyroutine.domain.chat.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.moneyroutine.domain.chat.dto.request.ChatRequestDto;
import com.ssafy.moneyroutine.domain.chat.dto.response.ChatResponseDto;
import com.ssafy.moneyroutine.domain.chat.entity.ChatAnalysisResult;
import com.ssafy.moneyroutine.domain.chat.entity.ChatPaymentContext;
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
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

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
    }

    @Test
    @DisplayName("returns unavailable message and skips llm when period has no data")
    void chat_noData_returnsUnavailableMessage() {
        given(memberRepository.findById(1L)).willReturn(Optional.of(member(1L)));
        given(chatPaymentContextService.build(anyLong(), any()))
                .willReturn(emptyContext());

        ChatResponseDto response = chatService.chat(1L, new ChatRequestDto("show spending summary"));

        assertThat(response.reply()).isEqualTo("\uD574\uB2F9 \uAE30\uAC04 \uC870\uD68C \uBD88\uAC00");
        verify(gmsApiClient, never()).call(any());
    }

    @Test
    @DisplayName("handles greeting as smalltalk without payment context lookup")
    void chat_smallTalk_skipsPaymentContextLookup() {
        given(memberRepository.findById(1L)).willReturn(Optional.of(member(1L)));

        ChatResponseDto response = chatService.chat(1L, new ChatRequestDto("\uC548\uB155"));

        assertThat(response.reply()).contains("\uC18C\uBE44 \uD328\uD134 \uBD84\uC11D \uCC57\uBD07");
        verify(chatPaymentContextService, never()).build(anyLong(), any());
        verify(gmsApiClient, never()).call(any());
    }

    @Test
    @DisplayName("routes out-of-domain question to domain fallback response")
    void chat_outOfDomain_returnsDomainFallback() {
        given(memberRepository.findById(1L)).willReturn(Optional.of(member(1L)));

        ChatResponseDto response = chatService.chat(1L, new ChatRequestDto("\uC624\uB298 \uB0A0\uC528 \uC5B4\uB54C?"));

        assertThat(response.reply()).contains("\uC18C\uBE44 \uD328\uD134 \uBD84\uC11D");
        assertThat(response.reply()).contains("\uACB0\uC81C \uB0B4\uC5ED");
        verify(chatPaymentContextService, never()).build(anyLong(), any());
        verify(gmsApiClient, never()).call(any());
    }

    @Test
    @DisplayName("falls back to deterministic answer when llm changes numeric values")
    void chat_llmNumericMismatch_fallsBackToDeterministicReply() {
        given(memberRepository.findById(1L)).willReturn(Optional.of(member(1L)));
        given(chatPaymentContextService.build(anyLong(), any()))
                .willReturn(contextWithData());
        given(gmsApiClient.call(any())).willReturn("total amount is 99,999 and count is 2");

        ChatResponseDto response = chatService.chat(1L, new ChatRequestDto("show total spending"));

        assertThat(response.reply()).doesNotContain("99,999");
        assertThat(response.reply()).contains("30,000");
        assertThat(response.reply()).contains("2");
    }

    @Test
    @DisplayName("removes markdown syntax from llm output when numeric values are consistent")
    void chat_llmMarkdown_isSanitizedToPlainText() {
        given(memberRepository.findById(1L)).willReturn(Optional.of(member(1L)));
        given(chatPaymentContextService.build(anyLong(), any()))
                .willReturn(contextWithData());
        given(gmsApiClient.call(any())).willReturn("### amount 30,000 count 2 ratio 100.0%");

        ChatResponseDto response = chatService.chat(1L, new ChatRequestDto("show total spending"));

        assertThat(response.reply()).isEqualTo("amount 30,000 count 2 ratio 100.0%");
        assertThat(response.reply()).doesNotContain("#");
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

    private ChatPaymentContext emptyContext() {
        return new ChatPaymentContext(
                new ChatPaymentContext.PeriodInfo("this month", LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31)),
                false,
                List.of(),
                new ChatPaymentContext.Summary(0L, 0, List.of(), List.of()),
                ChatAnalysisResult.empty()
        );
    }

    private ChatPaymentContext contextWithData() {
        ChatAnalysisResult.CategorySpending topCategory =
                new ChatAnalysisResult.CategorySpending("CAT-1", "transport", 30_000L, 2, 100.0);
        ChatAnalysisResult analysis = new ChatAnalysisResult(
                30_000L,
                2,
                List.of(new ChatAnalysisResult.MonthlySpending("2026-03", 30_000L, 2)),
                new ChatAnalysisResult.Trend(
                        List.of(new ChatAnalysisResult.TrendPoint("2026-03", 30_000L, 2)),
                        List.of(new ChatAnalysisResult.TrendPoint("2026-W12", 30_000L, 2)),
                        List.of(new ChatAnalysisResult.TrendPoint("2026-03-21", 30_000L, 2))
                ),
                List.of(topCategory),
                topCategory,
                List.of(),
                new ChatAnalysisResult.PeriodComparison(30_000L, 2, 20_000L, 2, 50.0)
        );

        return new ChatPaymentContext(
                new ChatPaymentContext.PeriodInfo("this month", LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31)),
                true,
                List.of(
                        new ChatPaymentContext.PaymentTransaction(
                                "TX-1",
                                LocalDate.of(2026, 3, 20),
                                null,
                                10_000L,
                                "station",
                                "CAT-1",
                                "transport",
                                "CARD",
                                "PAYMENT"
                        ),
                        new ChatPaymentContext.PaymentTransaction(
                                "TX-2",
                                LocalDate.of(2026, 3, 21),
                                null,
                                20_000L,
                                "taxi",
                                "CAT-1",
                                "transport",
                                "CARD",
                                "PAYMENT"
                        )
                ),
                new ChatPaymentContext.Summary(
                        30_000L,
                        2,
                        List.of(new ChatPaymentContext.MonthlyTotal("2026-03", 30_000L, 2)),
                        List.of(new ChatPaymentContext.CategoryTotal("CAT-1", "transport", 30_000L, 2, 100.0))
                ),
                analysis
        );
    }
}
