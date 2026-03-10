package com.ssafy.moneyroutine.domain.diagnosis.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.verify;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.moneyroutine.domain.diagnosis.dto.response.DiagnosisResponseDto;
import com.ssafy.moneyroutine.domain.diagnosis.entity.DiagnosisResult;
import com.ssafy.moneyroutine.domain.diagnosis.entity.DiagnosisStatus;
import com.ssafy.moneyroutine.domain.diagnosis.repository.DiagnosisPatternRepository;
import com.ssafy.moneyroutine.domain.diagnosis.repository.DiagnosisResultRepository;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DiagnosisServiceTest {

    @InjectMocks
    private DiagnosisService diagnosisService;

    @Mock
    private MemberRepository memberRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private DiagnosisResultRepository diagnosisResultRepository;
    @Mock
    private DiagnosisPatternRepository diagnosisPatternRepository;
    @Mock
    private GmsApiClient gmsApiClient;
    @Spy
    private ObjectMapper objectMapper;

    private Member member;
    private Transaction tx1, tx2;
    private DiagnosisResult savedResult;

    @BeforeEach
    void setUp() {
        member = Member.builder()
                .email("test@ssafy.com")
                .password("pw")
                .nickname("tester")
                .build();
        ReflectionTestUtils.setField(member, "id", 1L);

        tx1 = Transaction.builder()
                .member(member)
                .transactionUniqueNo("TX001")
                .sourceType(SourceType.CARD)
                .sourceId("1234567890123456")
                .transactionDate(LocalDate.of(2026, 1, 10))
                .transactionTime(LocalTime.of(23, 0))
                .transactionType("결제")
                .amount(50000L)
                .merchantName("편의점")
                .categoryId("CG-9ca85f66311a23d")
                .build();

        tx2 = Transaction.builder()
                .member(member)
                .transactionUniqueNo("TX002")
                .sourceType(SourceType.CARD)
                .sourceId("1234567890123456")
                .transactionDate(LocalDate.of(2026, 2, 5))
                .transactionTime(LocalTime.of(14, 0))
                .transactionType("결제")
                .amount(30000L)
                .merchantName("마트")
                .categoryId("CG-9ca85f66311a23d")
                .build();

        savedResult = DiagnosisResult.builder()
                .member(member)
                .status(DiagnosisStatus.PROCESSING)
                .dataPeriodStart(LocalDate.now().minusMonths(6))
                .dataPeriodEnd(LocalDate.now())
                .transactionCount(2)
                .build();
        ReflectionTestUtils.setField(savedResult, "id", 10L);
    }

    @Test
    @DisplayName("진단 성공 - LLM 응답으로 결과 생성")
    void diagnose_success_withLlmResponse() {
        // given
        given(memberRepository.findById(1L)).willReturn(Optional.of(member));
        given(transactionRepository
                .findAllByMemberIdAndTransactionDateBetweenOrderByTransactionDateDescTransactionTimeDesc(
                        anyLong(), any(), any()))
                .willReturn(List.of(tx1, tx2));
        given(diagnosisResultRepository.save(any())).willReturn(savedResult);
        given(diagnosisPatternRepository.save(any())).willAnswer(inv -> inv.getArgument(0));
        given(diagnosisPatternRepository.findAllByDiagnosisResultId(anyLong())).willReturn(List.of());

        given(gmsApiClient.callJson(anyString())).willAnswer(inv -> {
            Map<String, Object> result = new HashMap<>();
            result.put("typeName", "심야 충동 소비형");
            result.put("typeDescription", "심야에 충동적으로 소비하는 패턴입니다.");
            result.put("analysisSummary", "전체 2건 분석 결과 심야 소비 패턴이 감지되었습니다.");
            result.put("suggestions", List.of("심야 결제 자제하기", "24시간 룰 적용하기"));
            return result;
        });

        // when
        DiagnosisResponseDto result = diagnosisService.diagnose(1L);

        // then
        assertThat(result).isNotNull();
        verify(diagnosisResultRepository).save(any());
        verify(gmsApiClient).callJson(anyString());
    }

    @Test
    @DisplayName("진단 성공 - LLM 실패 시 룰 기반 폴백 동작")
    void diagnose_success_fallbackWhenLlmFails() {
        // given
        given(memberRepository.findById(1L)).willReturn(Optional.of(member));
        given(transactionRepository
                .findAllByMemberIdAndTransactionDateBetweenOrderByTransactionDateDescTransactionTimeDesc(
                        anyLong(), any(), any()))
                .willReturn(List.of(tx1, tx2));
        given(diagnosisResultRepository.save(any())).willReturn(savedResult);
        given(diagnosisPatternRepository.save(any())).willAnswer(inv -> inv.getArgument(0));
        given(diagnosisPatternRepository.findAllByDiagnosisResultId(anyLong())).willReturn(List.of());
        willThrow(new RuntimeException("LLM unavailable")).given(gmsApiClient).callJson(anyString());

        // when
        DiagnosisResponseDto result = diagnosisService.diagnose(1L);

        // then - 폴백으로도 정상 응답
        assertThat(result).isNotNull();
        verify(diagnosisResultRepository).save(any());
    }

    @Test
    @DisplayName("진단 실패 - 회원 없음")
    void diagnose_memberNotFound_throwsBusinessException() {
        // given
        given(memberRepository.findById(99L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> diagnosisService.diagnose(99L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining(ErrorCode.NOT_FOUND_MEMBER.getMessage());
    }

    @Test
    @DisplayName("진단 실패 - 거래내역 없음")
    void diagnose_noTransactions_throwsBusinessException() {
        // given
        given(memberRepository.findById(1L)).willReturn(Optional.of(member));
        given(transactionRepository
                .findAllByMemberIdAndTransactionDateBetweenOrderByTransactionDateDescTransactionTimeDesc(
                        anyLong(), any(), any()))
                .willReturn(List.of());

        // when & then
        assertThatThrownBy(() -> diagnosisService.diagnose(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining(ErrorCode.NOT_FOUND_RESOURCE.getMessage());
    }

    @Test
    @DisplayName("최신 진단 결과 조회 성공")
    void getLatest_success_returnsResult() {
        // given
        given(diagnosisResultRepository.findTopByMemberIdOrderByCreatedAtDesc(1L))
                .willReturn(Optional.of(savedResult));
        given(diagnosisPatternRepository.findAllByDiagnosisResultId(10L)).willReturn(List.of());

        // when
        DiagnosisResponseDto result = diagnosisService.getLatest(1L);

        // then
        assertThat(result).isNotNull();
    }

    @Test
    @DisplayName("최신 진단 결과 조회 실패 - 결과 없음")
    void getLatest_notFound_throwsBusinessException() {
        // given
        given(diagnosisResultRepository.findTopByMemberIdOrderByCreatedAtDesc(1L))
                .willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> diagnosisService.getLatest(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining(ErrorCode.NOT_FOUND_RESOURCE.getMessage());
    }

    @Test
    @DisplayName("진단 이력 목록 조회 - 빈 목록 반환")
    void getHistory_empty_returnsEmptyList() {
        // given
        given(diagnosisResultRepository.findAllByMemberIdOrderByCreatedAtDesc(1L))
                .willReturn(List.of());

        // when
        var results = diagnosisService.getHistory(1L);

        // then
        assertThat(results).isEmpty();
    }
}
