package com.ssafy.moneyroutine.domain.autopsy.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.verify;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.moneyroutine.domain.autopsy.dto.response.AutopsyResponseDto;
import com.ssafy.moneyroutine.domain.autopsy.entity.AutopsyReport;
import com.ssafy.moneyroutine.domain.autopsy.entity.AutopsyStatus;
import com.ssafy.moneyroutine.domain.autopsy.repository.AutopsyReportRepository;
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
class AutopsyServiceTest {

    @InjectMocks
    private AutopsyService autopsyService;

    @Mock
    private MemberRepository memberRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private AutopsyReportRepository autopsyReportRepository;
    @Mock
    private GmsApiClient gmsApiClient;
    @Spy
    private ObjectMapper objectMapper;

    private Member member;
    private Transaction tx1, tx2;
    private AutopsyReport savedReport;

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
                .transactionDate(LocalDate.of(2026, 2, 10))
                .transactionTime(LocalTime.of(14, 0))
                .transactionType("결제")
                .amount(150000L)
                .merchantName("이마트")
                .categoryId("CG-4fa85f6425ad1d3")
                .build();

        // null categoryId 포함 — NPE 수정 검증용
        tx2 = Transaction.builder()
                .member(member)
                .transactionUniqueNo("TX002")
                .sourceType(SourceType.CARD)
                .sourceId("1234567890123456")
                .transactionDate(LocalDate.of(2026, 2, 20))
                .transactionTime(null)
                .transactionType("결제")
                .amount(80000L)
                .merchantName("편의점")
                .categoryId(null)
                .build();

        savedReport = AutopsyReport.builder()
                .member(member)
                .status(AutopsyStatus.PROCESSING)
                .targetYear(2026)
                .targetMonth(2)
                .totalSpent(230000L)
                .transactionCount(2)
                .prevMonthSpent(null)
                .suspectProfiles("[]")
                .timelineData("[]")
                .evidenceAnalysis("{}")
                .build();
        ReflectionTestUtils.setField(savedReport, "id", 20L);
    }

    @Test
    @DisplayName("부검 리포트 생성 성공 - LLM 응답 반영")
    void autopsy_success_withLlmResponse() {
        // given
        given(memberRepository.findById(1L)).willReturn(Optional.of(member));
        given(autopsyReportRepository.findByMemberIdAndTargetYearAndTargetMonth(1L, 2026, 2))
                .willReturn(Optional.empty());
        given(transactionRepository.findByMemberIdAndYearMonth(1L, 2026, 2))
                .willReturn(List.of(tx1, tx2));
        given(transactionRepository.findByMemberIdAndYearMonth(1L, 2026, 1))
                .willReturn(List.of());
        given(autopsyReportRepository.save(any())).willReturn(savedReport);

        given(gmsApiClient.callJson(anyString())).willAnswer(inv -> {
            Map<String, Object> result = new HashMap<>();
            result.put("caseSummary", "2026년 2월 총 230,000원 지출, 2건 결제.");
            result.put("investigationResult", "대형마트 지출이 65%를 차지하며 높은 비중을 보입니다.");
            result.put("verdict", "대형마트 지출을 월 예산 내에서 관리하세요.");
            return result;
        });

        // when
        AutopsyResponseDto result = autopsyService.autopsy(1L, 2026, 2);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getTargetYear()).isEqualTo(2026);
        assertThat(result.getTargetMonth()).isEqualTo(2);
        verify(autopsyReportRepository).save(any());
        verify(gmsApiClient).callJson(anyString());
    }

    @Test
    @DisplayName("부검 리포트 생성 성공 - null categoryId가 있어도 NPE 없이 처리")
    void autopsy_success_nullCategoryIdHandled() {
        // given
        given(memberRepository.findById(1L)).willReturn(Optional.of(member));
        given(autopsyReportRepository.findByMemberIdAndTargetYearAndTargetMonth(1L, 2026, 2))
                .willReturn(Optional.empty());
        given(transactionRepository.findByMemberIdAndYearMonth(1L, 2026, 2))
                .willReturn(List.of(tx1, tx2)); // tx2는 categoryId=null
        given(transactionRepository.findByMemberIdAndYearMonth(1L, 2026, 1))
                .willReturn(List.of());
        given(autopsyReportRepository.save(any())).willReturn(savedReport);
        willThrow(new RuntimeException("LLM unavailable")).given(gmsApiClient).callJson(anyString());

        // when - NPE 없이 완료되어야 함
        AutopsyResponseDto result = autopsyService.autopsy(1L, 2026, 2);

        // then
        assertThat(result).isNotNull();
    }

    @Test
    @DisplayName("부검 리포트 생성 성공 - LLM 실패 시 룰 기반 폴백")
    void autopsy_success_fallbackWhenLlmFails() {
        // given
        given(memberRepository.findById(1L)).willReturn(Optional.of(member));
        given(autopsyReportRepository.findByMemberIdAndTargetYearAndTargetMonth(1L, 2026, 2))
                .willReturn(Optional.empty());
        given(transactionRepository.findByMemberIdAndYearMonth(1L, 2026, 2))
                .willReturn(List.of(tx1));
        given(transactionRepository.findByMemberIdAndYearMonth(1L, 2026, 1))
                .willReturn(List.of());
        given(autopsyReportRepository.save(any())).willReturn(savedReport);
        willThrow(new RuntimeException("LLM unavailable")).given(gmsApiClient).callJson(anyString());

        // when
        AutopsyResponseDto result = autopsyService.autopsy(1L, 2026, 2);

        // then
        assertThat(result).isNotNull();
    }

    @Test
    @DisplayName("부검 리포트 생성 실패 - 회원 없음")
    void autopsy_memberNotFound_throwsBusinessException() {
        // given
        given(memberRepository.findById(99L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> autopsyService.autopsy(99L, 2026, 2))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining(ErrorCode.NOT_FOUND_MEMBER.getMessage());
    }

    @Test
    @DisplayName("부검 리포트 생성 실패 - 동일 월 중복 요청")
    void autopsy_duplicateMonth_throwsBusinessException() {
        // given
        given(memberRepository.findById(1L)).willReturn(Optional.of(member));
        given(autopsyReportRepository.findByMemberIdAndTargetYearAndTargetMonth(1L, 2026, 2))
                .willReturn(Optional.of(savedReport));

        // when & then
        assertThatThrownBy(() -> autopsyService.autopsy(1L, 2026, 2))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining(ErrorCode.DUPLICATE_RESOURCE.getMessage());
    }

    @Test
    @DisplayName("부검 리포트 생성 실패 - 해당 월 거래 없음")
    void autopsy_noTransactions_throwsBusinessException() {
        // given
        given(memberRepository.findById(1L)).willReturn(Optional.of(member));
        given(autopsyReportRepository.findByMemberIdAndTargetYearAndTargetMonth(1L, 2026, 2))
                .willReturn(Optional.empty());
        given(transactionRepository.findByMemberIdAndYearMonth(1L, 2026, 2))
                .willReturn(List.of());

        // when & then
        assertThatThrownBy(() -> autopsyService.autopsy(1L, 2026, 2))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining(ErrorCode.NOT_FOUND_RESOURCE.getMessage());
    }

    @Test
    @DisplayName("부검 리포트 조회 성공")
    void getReport_success() {
        // given
        given(autopsyReportRepository.findByMemberIdAndTargetYearAndTargetMonth(1L, 2026, 2))
                .willReturn(Optional.of(savedReport));

        // when
        AutopsyResponseDto result = autopsyService.getReport(1L, 2026, 2);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getTargetYear()).isEqualTo(2026);
        assertThat(result.getTargetMonth()).isEqualTo(2);
    }

    @Test
    @DisplayName("부검 리포트 조회 실패 - 리포트 없음")
    void getReport_notFound_throwsBusinessException() {
        // given
        given(autopsyReportRepository.findByMemberIdAndTargetYearAndTargetMonth(1L, 2026, 2))
                .willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> autopsyService.getReport(1L, 2026, 2))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining(ErrorCode.NOT_FOUND_RESOURCE.getMessage());
    }

    @Test
    @DisplayName("부검 리포트 목록 조회 - 빈 목록")
    void getList_empty_returnsEmptyList() {
        // given
        given(autopsyReportRepository.findAllByMemberIdOrderByCreatedAtDesc(1L))
                .willReturn(List.of());

        // when
        var results = autopsyService.getList(1L);

        // then
        assertThat(results).isEmpty();
    }
}
