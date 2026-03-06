package com.ssafy.moneyroutine.domain.dashboard.dto.response;

import com.ssafy.moneyroutine.domain.transaction.entity.Transaction;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Builder;
import lombok.Getter;

@Schema(description = "거래 내역 항목")
@Getter
public class TransactionItemDto {

    @Schema(description = "거래 ID")
    private final Long id;

    @Schema(description = "거래 일자")
    private final LocalDate transactionDate;

    @Schema(description = "거래 시각")
    private final LocalTime transactionTime;

    @Schema(description = "가맹점명")
    private final String merchantName;

    @Schema(description = "카테고리 ID")
    private final String categoryId;

    @Schema(description = "거래 금액")
    private final Long amount;

    @Schema(description = "출처 타입 (CARD / ACCOUNT)")
    private final String sourceType;

    @Schema(description = "출처 ID (카드번호 / 계좌번호)")
    private final String sourceId;

    @Schema(description = "거래 유형")
    private final String transactionType;

    @Schema(description = "할인 금액")
    private final Long discountAmount;

    @Builder
    public TransactionItemDto(Long id, LocalDate transactionDate, LocalTime transactionTime,
                               String merchantName, String categoryId, Long amount,
                               String sourceType, String sourceId, String transactionType,
                               Long discountAmount) {
        this.id = id;
        this.transactionDate = transactionDate;
        this.transactionTime = transactionTime;
        this.merchantName = merchantName;
        this.categoryId = categoryId;
        this.amount = amount;
        this.sourceType = sourceType;
        this.sourceId = sourceId;
        this.transactionType = transactionType;
        this.discountAmount = discountAmount;
    }

    public static TransactionItemDto from(Transaction t) {
        return TransactionItemDto.builder()
                .id(t.getId())
                .transactionDate(t.getTransactionDate())
                .transactionTime(t.getTransactionTime())
                .merchantName(t.getMerchantName())
                .categoryId(t.getCategoryId())
                .amount(t.getAmount())
                .sourceType(t.getSourceType().name())
                .sourceId(t.getSourceId())
                .transactionType(t.getTransactionType())
                .discountAmount(t.getDiscountAmount())
                .build();
    }
}
