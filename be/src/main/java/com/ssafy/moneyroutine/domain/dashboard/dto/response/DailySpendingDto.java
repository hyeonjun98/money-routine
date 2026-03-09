package com.ssafy.moneyroutine.domain.dashboard.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Getter;

@Schema(description = "일별 소비 데이터")
@Getter
public class DailySpendingDto {

    @Schema(description = "날짜")
    private final LocalDate date;

    @Schema(description = "소비 금액")
    private final Long totalSpent;

    @Schema(description = "거래 건수")
    private final Long transactionCount;

    @Builder
    public DailySpendingDto(LocalDate date, Long totalSpent, Long transactionCount) {
        this.date = date;
        this.totalSpent = totalSpent;
        this.transactionCount = transactionCount;
    }
}
