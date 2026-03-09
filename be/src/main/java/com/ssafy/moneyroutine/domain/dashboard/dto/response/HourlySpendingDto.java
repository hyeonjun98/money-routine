package com.ssafy.moneyroutine.domain.dashboard.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Schema(description = "시간대별 소비 데이터")
@Getter
public class HourlySpendingDto {

    @Schema(description = "시간 (0~23)")
    private final int hour;

    @Schema(description = "소비 금액")
    private final Long amount;

    @Schema(description = "거래 건수")
    private final Long count;

    @Builder
    public HourlySpendingDto(int hour, Long amount, Long count) {
        this.hour = hour;
        this.amount = amount;
        this.count = count;
    }
}
