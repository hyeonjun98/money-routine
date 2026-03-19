package com.ssafy.moneyroutine.domain.chat.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;

import com.ssafy.moneyroutine.domain.chat.dto.request.ChatRequestDto;
import com.ssafy.moneyroutine.domain.chat.dto.response.ChatResponseDto;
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
            new ChatPeriod(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 3, 31), "최근 3개월");

    private static final ChatPaymentContext CONTEXT_WITH_DATA = new ChatPaymentContext(
            new ChatPaymentContext.PeriodInfo("최근 3개월", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 3, 31)),
            true,
            List.of(new ChatPaymentContext.PaymentTransaction(
                    "TX001",
                    LocalDate.of(2026, 2, 10),
                    null,
                    50_000L,
                    "스타벅스",
                    "CG-9ca85f66311a23d",
                    "생활",
                    "CARD",
                    "결제"
            )),
            new ChatPaymentContext.Summary(
                    50_000L,
                    1,
                    List.of(new ChatPaymentContext.MonthlyTotal("2026-02", 50_000L, 1)),
                    List.of(new ChatPaymentContext.CategoryTotal("CG-9ca85f66311a23d", "생활", 50_000L, 1, 100.0))
            )
    );

    private static final ChatPaymentContext EMPTY_CONTEXT = new ChatPaymentContext(
            new ChatPaymentContext.PeriodInfo("최근 3개월", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 3, 31)),
            false,
            List.of(),
            new ChatPaymentContext.Summary(0L, 0, List.of(), List.of())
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
    @DisplayName("AI 상담 성공 - LLM 응답 반환")
    void chat_success_returnsLlmReply() {
        given(memberRepository.findById(1L)).willReturn(Optional.of(member));
        given(gmsApiClient.call(anyString())).willReturn("스타벅스에서 50,000원 지출했어요.");

        ChatRequestDto request = new ChatRequestDto("이번 달 소비 분석해줘");
        ChatResponseDto result = chatService.chat(1L, request);

        assertThat(result.reply()).isEqualTo("스타벅스에서 50,000원 지출했어요.");
        verify(chatPaymentContextService).build(anyLong(), any(ChatPeriod.class));
        verify(chatPaymentContextJsonBuilder).build(any(ChatPaymentContext.class));
        verify(gmsApiClient).call(anyString());
    }

    @Test
    @DisplayName("데이터 없음 컨텍스트도 예외 없이 처리")
    void chat_success_emptyPaymentContext() {
        given(memberRepository.findById(1L)).willReturn(Optional.of(member));
        given(chatPaymentContextService.build(anyLong(), any(ChatPeriod.class))).willReturn(EMPTY_CONTEXT);
        given(chatPaymentContextJsonBuilder.build(any(ChatPaymentContext.class)))
                .willReturn("{\"dataAvailable\":false,\"summary\":{\"totalCount\":0}}");

        String[] capturedPrompt = new String[1];
        given(gmsApiClient.call(anyString())).willAnswer(invocation -> {
            capturedPrompt[0] = invocation.getArgument(0);
            return "해당 기간 조회 가능한 결제 내역이 없습니다.";
        });

        ChatRequestDto request = new ChatRequestDto("최근 소비 알려줘");
        ChatResponseDto result = chatService.chat(1L, request);

        assertThat(result.reply()).contains("없습니다");
        assertThat(capturedPrompt[0]).contains("dataAvailable");
        assertThat(capturedPrompt[0]).contains("조회 가능한 결제 데이터가 없습니다");
    }

    @Test
    @DisplayName("AI 상담 실패 - 회원 없음")
    void chat_memberNotFound_throwsBusinessException() {
        given(memberRepository.findById(99L)).willReturn(Optional.empty());

        ChatRequestDto request = new ChatRequestDto("소비 알려줘");

        assertThatThrownBy(() -> chatService.chat(99L, request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining(ErrorCode.NOT_FOUND_MEMBER.getMessage());
    }

    @Test
    @DisplayName("프롬프트에 닉네임, 기간, JSON 컨텍스트, 질문 포함")
    void chat_prompt_containsCoreFields() {
        given(memberRepository.findById(1L)).willReturn(Optional.of(member));

        String[] capturedPrompt = new String[1];
        given(gmsApiClient.call(anyString())).willAnswer(invocation -> {
            capturedPrompt[0] = invocation.getArgument(0);
            return "응답";
        });

        ChatRequestDto request = new ChatRequestDto("안녕");

        chatService.chat(1L, request);

        assertThat(capturedPrompt[0]).contains("tester");
        assertThat(capturedPrompt[0]).contains("PAYMENT_CONTEXT_JSON");
        assertThat(capturedPrompt[0]).contains("\"dataAvailable\":true");
        assertThat(capturedPrompt[0]).contains("안녕");
    }
}

