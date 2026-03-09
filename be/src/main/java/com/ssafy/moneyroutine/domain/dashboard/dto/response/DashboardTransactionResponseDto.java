package com.ssafy.moneyroutine.domain.dashboard.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Schema(description = "월간 거래내역 조회 응답")
@Getter
public class DashboardTransactionResponseDto {

    @Schema(description = "거래 목록")
    private final List<TransactionItemDto> transactions;

    @Schema(description = "페이지네이션")
    private final PaginationDto pagination;

    @Builder
    public DashboardTransactionResponseDto(List<TransactionItemDto> transactions, PaginationDto pagination) {
        this.transactions = transactions;
        this.pagination = pagination;
    }
}
