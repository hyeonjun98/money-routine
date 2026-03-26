package com.ssafy.moneyroutine.domain.chat.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;

import com.ssafy.moneyroutine.domain.chat.entity.ChatPeriod;
import com.ssafy.moneyroutine.domain.chat.entity.ChatPaymentContext;
import com.ssafy.moneyroutine.domain.chat.service.analysis.ChatAnalysisEngine;
import com.ssafy.moneyroutine.domain.chat.service.detection.ChatAnomalyDetectionEngine;
import com.ssafy.moneyroutine.domain.chat.service.payment.ChatCategoryNameResolver;
import com.ssafy.moneyroutine.domain.chat.service.payment.ChatPaymentContextService;
import com.ssafy.moneyroutine.domain.transaction.entity.SourceType;
import com.ssafy.moneyroutine.domain.transaction.entity.Transaction;
import com.ssafy.moneyroutine.domain.transaction.repository.TransactionRepository;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ChatPaymentContextServiceFilteringTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Test
    @DisplayName("includes card payments and account withdrawals, excludes account deposits")
    void build_includesCardAndAccountWithdrawalOnly() {
        ChatPaymentContextService service = new ChatPaymentContextService(
                transactionRepository,
                new ChatCategoryNameResolver(),
                new ChatAnalysisEngine(),
                new ChatAnomalyDetectionEngine()
        );

        ChatPeriod period = new ChatPeriod(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 1, 31),
                "2026-01"
        );

        List<Transaction> current = List.of(
                tx("CARD-1", SourceType.CARD, "결제", 10_000L, "CG-4fa85f6455cad4a"),
                tx("ACC-W-1", SourceType.ACCOUNT, "출금", 20_000L, null),
                tx("ACC-D-1", SourceType.ACCOUNT, "입금", 90_000L, null)
        );

        given(transactionRepository.findAllByMemberIdAndTransactionDateBetweenOrderByTransactionDateDescTransactionTimeDesc(
                anyLong(), any(LocalDate.class), any(LocalDate.class)))
                .willReturn(current, List.of());

        ChatPaymentContext context = service.build(1L, period);

        assertThat(context.dataAvailable()).isTrue();
        assertThat(context.transactions()).hasSize(2);
        assertThat(context.summary().totalAmount()).isEqualTo(30_000L);
        assertThat(context.summary().totalCount()).isEqualTo(2);
        assertThat(context.transactions())
                .extracting(ChatPaymentContext.PaymentTransaction::sourceType)
                .containsExactly("CARD", "ACCOUNT");
        assertThat(context.transactions())
                .extracting(ChatPaymentContext.PaymentTransaction::transactionType)
                .containsExactly("결제", "출금");
    }

    @Test
    @DisplayName("returns empty context when only account deposits exist")
    void build_returnsEmptyWhenOnlyDeposits() {
        ChatPaymentContextService service = new ChatPaymentContextService(
                transactionRepository,
                new ChatCategoryNameResolver(),
                new ChatAnalysisEngine(),
                new ChatAnomalyDetectionEngine()
        );

        ChatPeriod period = new ChatPeriod(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 1, 31),
                "2026-01"
        );

        List<Transaction> current = List.of(
                tx("ACC-D-1", SourceType.ACCOUNT, "입금", 90_000L, null)
        );

        given(transactionRepository.findAllByMemberIdAndTransactionDateBetweenOrderByTransactionDateDescTransactionTimeDesc(
                anyLong(), any(LocalDate.class), any(LocalDate.class)))
                .willReturn(current);

        ChatPaymentContext context = service.build(1L, period);

        assertThat(context.dataAvailable()).isFalse();
        assertThat(context.transactions()).isEmpty();
        assertThat(context.summary().totalAmount()).isZero();
        assertThat(context.summary().totalCount()).isZero();
    }

    private Transaction tx(
            String uniqueNo,
            SourceType sourceType,
            String transactionType,
            long amount,
            String categoryId
    ) {
        return Transaction.builder()
                .member(null)
                .transactionUniqueNo(uniqueNo)
                .sourceType(sourceType)
                .sourceId("SRC")
                .transactionDate(LocalDate.of(2026, 1, 10))
                .transactionTime(null)
                .transactionType(transactionType)
                .amount(amount)
                .merchantName("M")
                .categoryId(categoryId)
                .discountAmount(0L)
                .build();
    }
}
