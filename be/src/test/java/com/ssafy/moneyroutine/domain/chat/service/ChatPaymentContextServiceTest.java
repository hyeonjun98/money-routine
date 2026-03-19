package com.ssafy.moneyroutine.domain.chat.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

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
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ChatPaymentContextServiceTest {

    @InjectMocks
    private ChatPaymentContextService chatPaymentContextService;

    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private ChatCategoryNameResolver categoryNameResolver;

    private Member member;
    private ChatPeriod period;

    @BeforeEach
    void setUp() {
        member = Member.builder()
                .email("user@ssafy.com")
                .password("pw")
                .nickname("tester")
                .build();
        period = new ChatPeriod(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 3, 31), "최근 3개월");
    }

    @Test
    @DisplayName("결제 데이터가 없으면 빈 컨텍스트 반환")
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
    }

    @Test
    @DisplayName("지정 기간 결제 데이터가 JSON 컨텍스트로 정규화된다")
    void build_normalizesPaymentData() {
        Transaction tx1 = Transaction.builder()
                .member(member)
                .transactionUniqueNo("TX-1")
                .sourceType(SourceType.CARD)
                .sourceId("CARD-1")
                .transactionDate(LocalDate.of(2026, 3, 10))
                .transactionTime(LocalTime.of(9, 10))
                .transactionType("결제")
                .amount(100_000L)
                .merchantName("마트")
                .categoryId("CG-4fa85f6425ad1d3")
                .build();

        Transaction tx2 = Transaction.builder()
                .member(member)
                .transactionUniqueNo("TX-2")
                .sourceType(SourceType.CARD)
                .sourceId("CARD-1")
                .transactionDate(LocalDate.of(2026, 2, 20))
                .transactionTime(LocalTime.of(12, 30))
                .transactionType("결제")
                .amount(50_000L)
                .merchantName("주유소")
                .categoryId("CG-3fa85f6425e811e")
                .build();

        Transaction tx3 = Transaction.builder()
                .member(member)
                .transactionUniqueNo("TX-3")
                .sourceType(SourceType.CARD)
                .sourceId("CARD-1")
                .transactionDate(LocalDate.of(2026, 2, 1))
                .transactionTime(LocalTime.of(20, 0))
                .transactionType("결제")
                .amount(25_000L)
                .merchantName("편의점")
                .categoryId(null)
                .build();

        given(transactionRepository
                .findAllByMemberIdAndSourceTypeAndTransactionDateBetweenOrderByTransactionDateDescTransactionTimeDesc(
                        1L, SourceType.CARD, period.startDate(), period.endDate()))
                .willReturn(List.of(tx1, tx2, tx3));

        given(categoryNameResolver.resolveName("CG-4fa85f6425ad1d3")).willReturn("대형마트");
        given(categoryNameResolver.resolveName("CG-3fa85f6425e811e")).willReturn("주유");
        given(categoryNameResolver.resolveName("NONE")).willReturn("기타");

        ChatPaymentContext context = chatPaymentContextService.build(1L, period);

        assertThat(context.dataAvailable()).isTrue();
        assertThat(context.transactions()).hasSize(3);
        assertThat(context.summary().totalAmount()).isEqualTo(175_000L);
        assertThat(context.summary().totalCount()).isEqualTo(3);

        assertThat(context.summary().byMonth()).hasSize(2);
        assertThat(context.summary().byMonth().get(0).month()).isEqualTo("2026-02");
        assertThat(context.summary().byMonth().get(0).amount()).isEqualTo(75_000L);
        assertThat(context.summary().byMonth().get(0).count()).isEqualTo(2);
        assertThat(context.summary().byMonth().get(1).month()).isEqualTo("2026-03");
        assertThat(context.summary().byMonth().get(1).amount()).isEqualTo(100_000L);
        assertThat(context.summary().byMonth().get(1).count()).isEqualTo(1);

        assertThat(context.summary().byCategory()).hasSize(3);
        assertThat(context.summary().byCategory().get(0).categoryName()).isEqualTo("대형마트");
        assertThat(context.summary().byCategory().get(0).amount()).isEqualTo(100_000L);
        assertThat(context.summary().byCategory().get(1).categoryName()).isEqualTo("주유");
        assertThat(context.summary().byCategory().get(1).amount()).isEqualTo(50_000L);
        assertThat(context.summary().byCategory().get(2).categoryName()).isEqualTo("기타");
        assertThat(context.summary().byCategory().get(2).amount()).isEqualTo(25_000L);
    }

    @Test
    @DisplayName("결제 데이터 조회는 CARD 타입만 사용한다")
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

