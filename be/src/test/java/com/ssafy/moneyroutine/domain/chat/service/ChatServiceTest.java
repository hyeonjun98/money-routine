package com.ssafy.moneyroutine.domain.chat.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import com.ssafy.moneyroutine.domain.chat.dto.request.ChatRequestDto;
import com.ssafy.moneyroutine.domain.chat.dto.response.ChatResponseDto;
import com.ssafy.moneyroutine.domain.member.entity.Member;
import com.ssafy.moneyroutine.domain.member.repository.MemberRepository;
import com.ssafy.moneyroutine.domain.transaction.entity.SourceType;
import com.ssafy.moneyroutine.domain.transaction.entity.Transaction;
import com.ssafy.moneyroutine.domain.transaction.repository.TransactionRepository;
import com.ssafy.moneyroutine.global.error.ErrorCode;
import com.ssafy.moneyroutine.global.error.exception.BusinessException;
import com.ssafy.moneyroutine.global.gms.GmsApiClient;
import java.time.LocalDate;
import java.time.LocalTime;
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
    private TransactionRepository transactionRepository;
    @Mock
    private GmsApiClient gmsApiClient;

    private Member member;
    private Transaction txWithCategory, txNullCategory;

    @BeforeEach
    void setUp() {
        member = Member.builder()
                .email("test@ssafy.com")
                .password("pw")
                .nickname("tester")
                .build();
        ReflectionTestUtils.setField(member, "id", 1L);

        txWithCategory = Transaction.builder()
                .member(member)
                .transactionUniqueNo("TX001")
                .sourceType(SourceType.CARD)
                .sourceId("1234567890123456")
                .transactionDate(LocalDate.of(2026, 2, 10))
                .transactionTime(LocalTime.of(10, 0))
                .transactionType("결제")
                .amount(50000L)
                .merchantName("스타벅스")
                .categoryId("CG-9ca85f66311a23d")
                .build();

        txNullCategory = Transaction.builder()
                .member(member)
                .transactionUniqueNo("TX002")
                .sourceType(SourceType.CARD)
                .sourceId("1234567890123456")
                .transactionDate(LocalDate.of(2026, 2, 15))
                .transactionTime(LocalTime.of(20, 30))
                .transactionType("결제")
                .amount(30000L)
                .merchantName("편의점")
                .categoryId(null) // null categoryId — NPE 검증
                .build();
    }

    @Test
    @DisplayName("AI 상담 성공 - LLM 응답 반환")
    void chat_success_returnsLlmReply() {
        // given
        given(memberRepository.findById(1L)).willReturn(Optional.of(member));
        given(transactionRepository
                .findAllByMemberIdAndTransactionDateBetweenOrderByTransactionDateDescTransactionTimeDesc(
                        anyLong(), any(), any()))
                .willReturn(List.of(txWithCategory));
        given(gmsApiClient.call(anyString())).willReturn("안녕하세요! 스타벅스에서 50,000원 지출하셨네요.");

        ChatRequestDto request = new ChatRequestDto("이번 달 소비 분석해줘");

        // when
        ChatResponseDto result = chatService.chat(1L, request);

        // then
        assertThat(result.reply()).isEqualTo("안녕하세요! 스타벅스에서 50,000원 지출하셨네요.");
        verify(gmsApiClient).call(anyString());
    }

    @Test
    @DisplayName("AI 상담 성공 - null categoryId가 있어도 NPE 없이 처리")
    void chat_success_nullCategoryIdHandled() {
        // given
        given(memberRepository.findById(1L)).willReturn(Optional.of(member));
        given(transactionRepository
                .findAllByMemberIdAndTransactionDateBetweenOrderByTransactionDateDescTransactionTimeDesc(
                        anyLong(), any(), any()))
                .willReturn(List.of(txWithCategory, txNullCategory)); // null categoryId 포함
        given(gmsApiClient.call(anyString())).willReturn("분석 결과입니다.");

        ChatRequestDto request = new ChatRequestDto("소비 알려줘");

        // when - NPE 없이 완료되어야 함
        ChatResponseDto result = chatService.chat(1L, request);

        // then
        assertThat(result.reply()).isNotNull();
    }

    @Test
    @DisplayName("AI 상담 성공 - 거래 내역 없을 때 컨텍스트 없이 응답")
    void chat_success_noTransactions() {
        // given
        given(memberRepository.findById(1L)).willReturn(Optional.of(member));
        given(transactionRepository
                .findAllByMemberIdAndTransactionDateBetweenOrderByTransactionDateDescTransactionTimeDesc(
                        anyLong(), any(), any()))
                .willReturn(List.of());
        given(gmsApiClient.call(anyString())).willReturn("최근 3개월 거래 내역이 없습니다.");

        ChatRequestDto request = new ChatRequestDto("내 소비 알려줘");

        // when
        ChatResponseDto result = chatService.chat(1L, request);

        // then
        assertThat(result.reply()).isNotNull();
        verify(gmsApiClient).call(anyString());
    }

    @Test
    @DisplayName("AI 상담 실패 - 회원 없음")
    void chat_memberNotFound_throwsBusinessException() {
        // given
        given(memberRepository.findById(99L)).willReturn(Optional.empty());

        ChatRequestDto request = new ChatRequestDto("소비 알려줘");

        // when & then
        assertThatThrownBy(() -> chatService.chat(99L, request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining(ErrorCode.NOT_FOUND_MEMBER.getMessage());
    }

    @Test
    @DisplayName("프롬프트에 사용자 닉네임 포함 여부 확인")
    void chat_prompt_containsNickname() {
        // given
        given(memberRepository.findById(1L)).willReturn(Optional.of(member));
        given(transactionRepository
                .findAllByMemberIdAndTransactionDateBetweenOrderByTransactionDateDescTransactionTimeDesc(
                        anyLong(), any(), any()))
                .willReturn(List.of(txWithCategory));

        String[] capturedPrompt = new String[1];
        given(gmsApiClient.call(anyString())).willAnswer(inv -> {
            capturedPrompt[0] = inv.getArgument(0);
            return "응답";
        });

        ChatRequestDto request = new ChatRequestDto("안녕");

        // when
        chatService.chat(1L, request);

        // then - 프롬프트에 닉네임 포함
        assertThat(capturedPrompt[0]).contains("tester");
        assertThat(capturedPrompt[0]).contains("안녕");
    }
}
