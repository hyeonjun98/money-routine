package com.ssafy.moneyroutine.domain.chat.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import com.ssafy.moneyroutine.domain.chat.entity.ChatAnalysisResult;
import com.ssafy.moneyroutine.domain.chat.entity.ChatPaymentContext;
import com.ssafy.moneyroutine.domain.chat.entity.ChatPeriod;
import com.ssafy.moneyroutine.domain.chat.service.analysis.ChatAnalysisEngine;
import com.ssafy.moneyroutine.domain.chat.service.detection.ChatAnomalyDetectionEngine;
import com.ssafy.moneyroutine.domain.chat.service.payment.ChatCategoryNameResolver;
import com.ssafy.moneyroutine.domain.chat.service.payment.ChatPaymentContextService;
import com.ssafy.moneyroutine.domain.member.entity.Member;
import com.ssafy.moneyroutine.domain.transaction.entity.SourceType;
import com.ssafy.moneyroutine.domain.transaction.entity.Transaction;
import com.ssafy.moneyroutine.domain.transaction.repository.TransactionRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ChatPaymentContextServiceTest {

    @InjectMocks
    private ChatPaymentContextService chatPaymentContextService;

    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private ChatCategoryNameResolver categoryNameResolver;
    @Spy
    private ChatAnalysisEngine chatAnalysisEngine = new ChatAnalysisEngine();
    @Spy
    private ChatAnomalyDetectionEngine chatAnomalyDetectionEngine = new ChatAnomalyDetectionEngine();

    private Member member;
    private ChatPeriod period;

    @BeforeEach
    void setUp() {
        member = Member.builder()
                .email("user@ssafy.com")
                .password("pw")
                .nickname("tester")
                .build();
        period = new ChatPeriod(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 3, 31), "recent 3 months");
    }

    @Test
    @DisplayName("returns empty context when no payment exists in period")
    void build_emptyContext_whenNoPaymentData() {
        given(transactionRepository
                .findAllByMemberIdAndSourceTypeAndTransactionDateBetweenOrderByTransactionDateDescTransactionTimeDesc(
                        1L, SourceType.CARD, period.startDate(), period.endDate()))
                .willReturn(List.of());

        ChatPaymentContext context = chatPaymentContextService.build(1L, period);

        assertThat(context.dataAvailable()).isFalse();
        assertThat(context.transactions()).isEmpty();
        assertThat(context.summary().totalAmount()).isZero();
        assertThat(context.summary().totalCount()).isZero();
        assertThat(context.analysis()).isEqualTo(ChatAnalysisResult.empty());
    }

    @Test
    @DisplayName("normalizes payment data and computes summary and analysis")
    void build_normalizesPaymentData() {
        Transaction tx1 = Transaction.builder()
                .member(member)
                .transactionUniqueNo("TX-1")
                .sourceType(SourceType.CARD)
                .sourceId("CARD-1")
                .transactionDate(LocalDate.of(2026, 3, 10))
                .transactionTime(LocalTime.of(9, 10))
                .transactionType("PAYMENT")
                .amount(100_000L)
                .merchantName("Mart")
                .categoryId("CG-4fa85f6425ad1d3")
                .build();

        Transaction tx2 = Transaction.builder()
                .member(member)
                .transactionUniqueNo("TX-2")
                .sourceType(SourceType.CARD)
                .sourceId("CARD-1")
                .transactionDate(LocalDate.of(2026, 2, 20))
                .transactionTime(LocalTime.of(12, 30))
                .transactionType("PAYMENT")
                .amount(50_000L)
                .merchantName("Gas")
                .categoryId("CG-3fa85f6425e811e")
                .build();

        Transaction tx3 = Transaction.builder()
                .member(member)
                .transactionUniqueNo("TX-3")
                .sourceType(SourceType.CARD)
                .sourceId("CARD-1")
                .transactionDate(LocalDate.of(2026, 2, 1))
                .transactionTime(LocalTime.of(20, 0))
                .transactionType("PAYMENT")
                .amount(25_000L)
                .merchantName("Store")
                .categoryId(null)
                .build();

        given(transactionRepository
                .findAllByMemberIdAndSourceTypeAndTransactionDateBetweenOrderByTransactionDateDescTransactionTimeDesc(
                        1L, SourceType.CARD, period.startDate(), period.endDate()))
                .willReturn(List.of(tx1, tx2, tx3));

        given(categoryNameResolver.resolveName("CG-4fa85f6425ad1d3")).willReturn("LargeMart");
        given(categoryNameResolver.resolveName("CG-3fa85f6425e811e")).willReturn("Fuel");
        given(categoryNameResolver.resolveName("NONE")).willReturn("Etc");

        ChatPaymentContext context = chatPaymentContextService.build(1L, period);

        assertThat(context.dataAvailable()).isTrue();
        assertThat(context.transactions()).hasSize(3);

        assertThat(context.summary().totalAmount()).isEqualTo(175_000L);
        assertThat(context.summary().totalCount()).isEqualTo(3);
        assertThat(context.summary().byMonth())
                .extracting(ChatPaymentContext.MonthlyTotal::month, ChatPaymentContext.MonthlyTotal::amount)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("2026-02", 75_000L),
                        org.assertj.core.groups.Tuple.tuple("2026-03", 100_000L)
                );
        assertThat(context.summary().byCategory())
                .extracting(ChatPaymentContext.CategoryTotal::categoryName, ChatPaymentContext.CategoryTotal::amount)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("LargeMart", 100_000L),
                        org.assertj.core.groups.Tuple.tuple("Fuel", 50_000L),
                        org.assertj.core.groups.Tuple.tuple("Etc", 25_000L)
                );

        assertThat(context.analysis().totalPaymentAmount()).isEqualTo(175_000L);
        assertThat(context.analysis().totalPaymentCount()).isEqualTo(3);
        assertThat(context.analysis().monthlyTotals())
                .extracting(ChatAnalysisResult.MonthlySpending::month, ChatAnalysisResult.MonthlySpending::amount)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("2026-02", 75_000L),
                        org.assertj.core.groups.Tuple.tuple("2026-03", 100_000L)
                );
        assertThat(context.analysis().trend().monthly())
                .extracting(ChatAnalysisResult.TrendPoint::unit, ChatAnalysisResult.TrendPoint::amount)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("2026-02", 75_000L),
                        org.assertj.core.groups.Tuple.tuple("2026-03", 100_000L)
                );
        assertThat(context.analysis().trend().weekly())
                .extracting(ChatAnalysisResult.TrendPoint::unit, ChatAnalysisResult.TrendPoint::amount)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("2026-W05", 25_000L),
                        org.assertj.core.groups.Tuple.tuple("2026-W08", 50_000L),
                        org.assertj.core.groups.Tuple.tuple("2026-W11", 100_000L)
                );
        assertThat(context.analysis().trend().daily())
                .extracting(ChatAnalysisResult.TrendPoint::unit, ChatAnalysisResult.TrendPoint::amount)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("2026-02-01", 25_000L),
                        org.assertj.core.groups.Tuple.tuple("2026-02-20", 50_000L),
                        org.assertj.core.groups.Tuple.tuple("2026-03-10", 100_000L)
                );
        assertThat(context.analysis().categories())
                .extracting(ChatAnalysisResult.CategorySpending::categoryName, ChatAnalysisResult.CategorySpending::amount)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("LargeMart", 100_000L),
                        org.assertj.core.groups.Tuple.tuple("Fuel", 50_000L),
                        org.assertj.core.groups.Tuple.tuple("Etc", 25_000L)
                );
        assertThat(context.analysis().topCategory()).isNotNull();
        assertThat(context.analysis().topCategory().categoryName()).isEqualTo("LargeMart");
        assertThat(context.analysis().topCategory().amount()).isEqualTo(100_000L);
        assertThat(context.analysis().anomalies()).isEmpty();
    }

    @Test
    @DisplayName("queries card-only transactions for chatbot payment context")
    void build_usesCardOnlyRepositoryQuery() {
        given(transactionRepository
                .findAllByMemberIdAndSourceTypeAndTransactionDateBetweenOrderByTransactionDateDescTransactionTimeDesc(
                        1L, SourceType.CARD, period.startDate(), period.endDate()))
                .willReturn(List.of());

        chatPaymentContextService.build(1L, period);

        verify(transactionRepository)
                .findAllByMemberIdAndSourceTypeAndTransactionDateBetweenOrderByTransactionDateDescTransactionTimeDesc(
                        eq(1L), eq(SourceType.CARD), eq(period.startDate()), eq(period.endDate()));
    }
}
