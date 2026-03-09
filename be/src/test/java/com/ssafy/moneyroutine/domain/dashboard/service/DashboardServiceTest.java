package com.ssafy.moneyroutine.domain.dashboard.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.given;

import com.ssafy.moneyroutine.domain.category.repository.CategoryRepository;
import com.ssafy.moneyroutine.domain.dashboard.dto.response.DashboardDailyResponseDto;
import com.ssafy.moneyroutine.domain.dashboard.dto.response.DashboardHourlyResponseDto;
import com.ssafy.moneyroutine.domain.dashboard.dto.response.DashboardSummaryResponseDto;
import com.ssafy.moneyroutine.domain.dashboard.dto.response.DashboardTransactionResponseDto;
import com.ssafy.moneyroutine.domain.dashboard.dto.response.DashboardTrendsResponseDto;
import com.ssafy.moneyroutine.domain.member.entity.Member;
import com.ssafy.moneyroutine.domain.transaction.entity.SourceType;
import com.ssafy.moneyroutine.domain.transaction.entity.Transaction;
import com.ssafy.moneyroutine.domain.transaction.repository.TransactionRepository;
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
import java.util.ArrayList;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @InjectMocks
    private DashboardService dashboardService;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private CategoryRepository categoryRepository;

    private Member member;
    private Transaction tx1, tx2;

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
                .transactionDate(LocalDate.of(2026, 2, 1))
                .transactionTime(LocalTime.of(10, 0))
                .transactionType("결제")
                .amount(50000L)
                .merchantName("스타벅스")
                .categoryId("CG-9ca85f66311a23d")
                .build();

        tx2 = Transaction.builder()
                .member(member)
                .transactionUniqueNo("TX002")
                .sourceType(SourceType.CARD)
                .sourceId("1234567890123456")
                .transactionDate(LocalDate.of(2026, 2, 15))
                .transactionTime(LocalTime.of(19, 30))
                .transactionType("결제")
                .amount(30000L)
                .merchantName("배달의민족")
                .categoryId("CG-9ca85f66311a23d")
                .build();
    }

    @Test
    @DisplayName("월간 소비 요약 - 총액 및 카테고리 집계 정상")
    void getSummary_normalMonth_returnsCorrectTotals() {
        // given
        given(transactionRepository.findByMemberIdAndYearMonth(1L, 2026, 2))
                .willReturn(List.of(tx1, tx2));
        given(transactionRepository.findByMemberIdAndYearMonth(1L, 2026, 1))
                .willReturn(List.of());
        given(categoryRepository.findByCategoryId("CG-9ca85f66311a23d"))
                .willReturn(Optional.empty());

        // when
        DashboardSummaryResponseDto result = dashboardService.getSummary(1L, "2026-02");

        // then
        assertThat(result.getMonth()).isEqualTo("2026-02");
        assertThat(result.getTotalSpent()).isEqualTo(80000L);
        assertThat(result.getPrevMonthSpent()).isEqualTo(0L);
        assertThat(result.getTransactionCount()).isEqualTo(2L);
        assertThat(result.getCategorySummary()).hasSize(1);
        assertThat(result.getTopCategory()).isNotNull();
        assertThat(result.getTopCategory().getAmount()).isEqualTo(80000L);
    }

    @Test
    @DisplayName("월간 소비 요약 - 전월 대비 변화율 계산")
    void getSummary_withPrevMonth_calculatesChangePercent() {
        // given
        given(transactionRepository.findByMemberIdAndYearMonth(1L, 2026, 2))
                .willReturn(List.of(tx1, tx2)); // 80000
        given(transactionRepository.findByMemberIdAndYearMonth(1L, 2026, 1))
                .willReturn(List.of(tx1)); // 50000
        given(categoryRepository.findByCategoryId(anyString())).willReturn(Optional.empty());

        // when
        DashboardSummaryResponseDto result = dashboardService.getSummary(1L, "2026-02");

        // then
        // (80000 - 50000) / 50000 * 100 = 60.0%
        assertThat(result.getChangePercent()).isEqualTo(60.0);
    }

    @Test
    @DisplayName("월간 소비 요약 - 거래 없으면 0 반환")
    void getSummary_noTransactions_returnsAllZero() {
        // given
        given(transactionRepository.findByMemberIdAndYearMonth(anyLong(), anyInt(), anyInt()))
                .willReturn(List.of());

        // when
        DashboardSummaryResponseDto result = dashboardService.getSummary(1L, "2026-02");

        // then
        assertThat(result.getTotalSpent()).isEqualTo(0L);
        assertThat(result.getTransactionCount()).isEqualTo(0L);
        assertThat(result.getTopCategory()).isNull();
        assertThat(result.getCategorySummary()).isEmpty();
    }

    @Test
    @DisplayName("거래내역 조회 - 전체 카테고리 페이지네이션")
    void getTransactions_allCategory_returnsPaginatedResult() {
        // given
        given(transactionRepository.findByMemberIdAndYearMonthAndCategory(
                eq(1L), eq(2026), eq(2), isNull(), any(Pageable.class)))
                .willReturn(new PageImpl<>(List.of(tx1, tx2)));

        // when
        DashboardTransactionResponseDto result = dashboardService.getTransactions(1L, "2026-02", "all", 1, 20);

        // then
        assertThat(result.getTransactions()).hasSize(2);
        assertThat(result.getPagination().getPage()).isEqualTo(1);
        assertThat(result.getPagination().getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("월별 추이 - 요청 개월 수만큼 결과 반환")
    void getTrends_requestedMonths_returnsCorrectSize() {
        // given
        given(transactionRepository.findMonthlyTotals(anyLong(), any(), any()))
                .willReturn(List.of());

        // when
        DashboardTrendsResponseDto result = dashboardService.getTrends(1L, 6);

        // then
        assertThat(result.getTrends()).hasSize(6);
        result.getTrends().forEach(trend -> {
            assertThat(trend.getTotalSpent()).isEqualTo(0L);
            assertThat(trend.getTransactionCount()).isEqualTo(0L);
        });
    }

    @Test
    @DisplayName("일별 소비 - 결과 날짜 오름차순 정렬")
    void getDaily_returnsAscendingByDate() {
        // given
        Object[] row1 = {LocalDate.of(2026, 2, 15), 30000L, 1L};
        Object[] row2 = {LocalDate.of(2026, 2, 1), 50000L, 1L};
        given(transactionRepository.findDailyTotals(1L, 2026, 2))
                .willReturn(List.of(row1, row2));

        // when
        DashboardDailyResponseDto result = dashboardService.getDaily(1L, "2026-02");

        // then
        assertThat(result.getDaily()).hasSize(2);
        assertThat(result.getDaily().get(0).getDate()).isEqualTo(LocalDate.of(2026, 2, 1));
        assertThat(result.getDaily().get(1).getDate()).isEqualTo(LocalDate.of(2026, 2, 15));
    }

    @Test
    @DisplayName("시간대별 소비 - 항상 0~23시 24개 반환")
    void getHourly_always24Hours() {
        // given
        given(transactionRepository.findHourlyTotals(1L, 2026, 2))
                .willReturn(List.of());

        // when
        DashboardHourlyResponseDto result = dashboardService.getHourly(1L, "2026-02");

        // then
        assertThat(result.getHourly()).hasSize(24);
        assertThat(result.getHourly().get(0).getHour()).isEqualTo(0);
        assertThat(result.getHourly().get(23).getHour()).isEqualTo(23);
        result.getHourly().forEach(h -> assertThat(h.getAmount()).isEqualTo(0L));
    }

    @Test
    @DisplayName("시간대별 소비 - 특정 시간대 데이터 정확히 매핑")
    void getHourly_withData_correctlyMapped() {
        // given
        List<Object[]> rows = new ArrayList<>();
        rows.add(new Object[]{12, 125000L, 4L}); // 12시, 125000원, 4건
        given(transactionRepository.findHourlyTotals(1L, 2026, 2))
                .willReturn(rows);

        // when
        DashboardHourlyResponseDto result = dashboardService.getHourly(1L, "2026-02");

        // then
        assertThat(result.getHourly().get(12).getAmount()).isEqualTo(125000L);
        assertThat(result.getHourly().get(12).getCount()).isEqualTo(4L);
        assertThat(result.getHourly().get(0).getAmount()).isEqualTo(0L);
    }
}
