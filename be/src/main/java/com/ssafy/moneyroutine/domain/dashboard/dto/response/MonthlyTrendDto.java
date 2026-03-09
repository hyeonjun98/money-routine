package com.ssafy.moneyroutine.domain.dashboard.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Schema(description = "월별 소비 추이")
@Getter
public class MonthlyTrendDto {

    @Schema(description = "월 (YYYY-MM)")
    private final String month;

    @Schema(description = "총 소비 금액")
    private final Long totalSpent;

    @Schema(description = "거래 건수")
    private final Long transactionCount;

    @Builder
    public MonthlyTrendDto(String month, Long totalSpent, Long transactionCount) {
        this.month = month;
        this.totalSpent = totalSpent;
        this.transactionCount = transactionCount;
    }
}
