package com.ssafy.moneyroutine.domain.chat.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;

import com.ssafy.moneyroutine.domain.chat.dto.request.ChatRequestDto;
import com.ssafy.moneyroutine.domain.chat.dto.response.ChatResponseDto;
import com.ssafy.moneyroutine.domain.chat.entity.ChatAnalysisResult;
import com.ssafy.moneyroutine.domain.chat.entity.ChatPaymentContext;
import com.ssafy.moneyroutine.domain.chat.entity.ChatPeriod;
import com.ssafy.moneyroutine.domain.chat.service.payment.ChatPaymentContextJsonBuilder;
import com.ssafy.moneyroutine.domain.chat.service.payment.ChatPaymentContextService;
import com.ssafy.moneyroutine.domain.chat.service.period.ChatPeriodInterpreter;
import com.ssafy.moneyroutine.domain.member.entity.Member;
import com.ssafy.moneyroutine.domain.member.repository.MemberRepository;
import com.ssafy.moneyroutine.global.error.ErrorCode;
import com.ssafy.moneyroutine.global.error.exception.BusinessException;
import com.ssafy.moneyroutine.global.gms.GmsApiClient;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

    @InjectMocks
    private ChatService chatService;

    @Mock
    private MemberRepository memberRepository;
    @Mock
    private ChatPeriodInterpreter chatPeriodInterpreter;
    @Mock
    private ChatPaymentContextService chatPaymentContextService;
    @Mock
    private ChatPaymentContextJsonBuilder chatPaymentContextJsonBuilder;
    @Mock
    private GmsApiClient gmsApiClient;

    private static final ChatPeriod DEFAULT_PERIOD =
            new ChatPeriod(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 3, 31), "recent 3 months");

    private static final ChatAnalysisResult CONTEXT_ANALYSIS = new ChatAnalysisResult(
            50_000L,
            1,
            List.of(new ChatAnalysisResult.MonthlySpending("2026-02", 50_000L, 1)),
            new ChatAnalysisResult.Trend(
                    List.of(new ChatAnalysisResult.TrendPoint("2026-02", 50_000L, 1)),
                    List.of(new ChatAnalysisResult.TrendPoint("2026-W07", 50_000L, 1)),
                    List.of(new ChatAnalysisResult.TrendPoint("2026-02-10", 50_000L, 1))
            ),
            List.of(new ChatAnalysisResult.CategorySpending("CG-9ca85f66311a23d", "Living", 50_000L, 1, 100.0)),
            new ChatAnalysisResult.CategorySpending("CG-9ca85f66311a23d", "Living", 50_000L, 1, 100.0),
            List.of()
    );

    private static final ChatPaymentContext CONTEXT_WITH_DATA = new ChatPaymentContext(
            new ChatPaymentContext.PeriodInfo("recent 3 months", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 3, 31)),
            true,
            List.of(new ChatPaymentContext.PaymentTransaction(
                    "TX001",
                    LocalDate.of(2026, 2, 10),
                    null,
                    50_000L,
                    "Merchant",
                    "CG-9ca85f66311a23d",
                    "Living",
                    "CARD",
                    "PAYMENT"
            )),
            new ChatPaymentContext.Summary(
                    50_000L,
                    1,
                    List.of(new ChatPaymentContext.MonthlyTotal("2026-02", 50_000L, 1)),
                    List.of(new ChatPaymentContext.CategoryTotal("CG-9ca85f66311a23d", "Living", 50_000L, 1, 100.0))
            ),
            CONTEXT_ANALYSIS
    );

    private static final ChatPaymentContext EMPTY_CONTEXT = new ChatPaymentContext(
            new ChatPaymentContext.PeriodInfo("recent 3 months", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 3, 31)),
            false,
            List.of(),
            new ChatPaymentContext.Summary(0L, 0, List.of(), List.of()),
            ChatAnalysisResult.empty()
    );

    private Member member;

    @BeforeEach
    void setUp() {
        member = Member.builder()
                .email("test@ssafy.com")
                .password("pw")
                .nickname("tester")
                .build();
        ReflectionTestUtils.setField(member, "id", 1L);

        lenient().when(chatPeriodInterpreter.resolve(anyString(), any(LocalDate.class)))
                .thenReturn(DEFAULT_PERIOD);
        lenient().when(chatPaymentContextService.build(anyLong(), any(ChatPeriod.class)))
                .thenReturn(CONTEXT_WITH_DATA);
        lenient().when(chatPaymentContextJsonBuilder.build(any(ChatPaymentContext.class)))
                .thenReturn("{\"dataAvailable\":true,\"summary\":{\"totalCount\":1}}");
    }

    @Test
    @DisplayName("returns llm reply when chat request succeeds")
    void chat_success_returnsLlmReply() {
        given(memberRepository.findById(1L)).willReturn(Optional.of(member));
        given(gmsApiClient.call(anyString())).willReturn("You spent 50,000 at Merchant.");

        ChatRequestDto request = new ChatRequestDto("Analyze my spending this month.");
        ChatResponseDto result = chatService.chat(1L, request);

        assertThat(result.reply()).isEqualTo("You spent 50,000 at Merchant.");
        verify(chatPaymentContextService).build(anyLong(), any(ChatPeriod.class));
        verify(chatPaymentContextJsonBuilder).build(any(ChatPaymentContext.class));
        verify(gmsApiClient).call(anyString());
    }

    @Test
    @DisplayName("handles empty payment context without exception")
    void chat_success_emptyPaymentContext() {
        given(memberRepository.findById(1L)).willReturn(Optional.of(member));
        given(chatPaymentContextService.build(anyLong(), any(ChatPeriod.class))).willReturn(EMPTY_CONTEXT);
        given(chatPaymentContextJsonBuilder.build(any(ChatPaymentContext.class)))
                .willReturn("{\"dataAvailable\":false,\"summary\":{\"totalCount\":0}}");

        String[] capturedPrompt = new String[1];
        given(gmsApiClient.call(anyString())).willAnswer(invocation -> {
            capturedPrompt[0] = invocation.getArgument(0);
            return "No payment data in the selected period.";
        });

        ChatRequestDto request = new ChatRequestDto("Show recent spending.");
        ChatResponseDto result = chatService.chat(1L, request);

        assertThat(result.reply()).contains("No payment data");
        assertThat(capturedPrompt[0]).contains("dataAvailable");
        assertThat(capturedPrompt[0]).contains("조회 가능한 결제 데이터가 없습니다");
    }

    @Test
    @DisplayName("throws business exception when member does not exist")
    void chat_memberNotFound_throwsBusinessException() {
        given(memberRepository.findById(99L)).willReturn(Optional.empty());

        ChatRequestDto request = new ChatRequestDto("Show spending.");

        assertThatThrownBy(() -> chatService.chat(99L, request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining(ErrorCode.NOT_FOUND_MEMBER.getMessage());
    }

    @Test
    @DisplayName("prompt contains nickname period json context and question")
    void chat_prompt_containsCoreFields() {
        given(memberRepository.findById(1L)).willReturn(Optional.of(member));

        String[] capturedPrompt = new String[1];
        given(gmsApiClient.call(anyString())).willAnswer(invocation -> {
            capturedPrompt[0] = invocation.getArgument(0);
            return "ok";
        });

        ChatRequestDto request = new ChatRequestDto("hello");

        chatService.chat(1L, request);

        assertThat(capturedPrompt[0]).contains("tester");
        assertThat(capturedPrompt[0]).contains("PAYMENT_CONTEXT_JSON");
        assertThat(capturedPrompt[0]).contains("\"dataAvailable\":true");
        assertThat(capturedPrompt[0]).contains("hello");
    }

    @Test
    @DisplayName("limits requested period to recent six months before building chat context")
    void chat_limitsPeriodToRecentSixMonths() {
        given(memberRepository.findById(1L)).willReturn(Optional.of(member));

        LocalDate today = LocalDate.now();
        ChatPeriod outOfRangePeriod = new ChatPeriod(
                today.minusYears(2),
                today.minusYears(2).plusMonths(1),
                "2024-01 ~ 2024-02");

        given(chatPeriodInterpreter.resolve(anyString(), any(LocalDate.class))).willReturn(outOfRangePeriod);
        given(chatPaymentContextService.build(anyLong(), any(ChatPeriod.class))).willReturn(EMPTY_CONTEXT);
        given(chatPaymentContextJsonBuilder.build(any(ChatPaymentContext.class)))
                .willReturn("{\"dataAvailable\":false,\"summary\":{\"totalCount\":0}}");
        given(gmsApiClient.call(anyString())).willReturn("No payment data in the selected period.");

        chatService.chat(1L, new ChatRequestDto("2024년 1월 소비 분석해줘"));

        ArgumentCaptor<ChatPeriod> periodCaptor = ArgumentCaptor.forClass(ChatPeriod.class);
        verify(chatPaymentContextService).build(eq(1L), periodCaptor.capture());

        ChatPeriod limitedPeriod = periodCaptor.getValue();
        assertThat(limitedPeriod.startDate()).isEqualTo(today.minusMonths(6));
        assertThat(limitedPeriod.endDate()).isEqualTo(today);
        assertThat(limitedPeriod.description()).contains("최근 6개월");
    }
}
