package com.ssafy.moneyroutine.domain.dashboard.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Schema(description = "일별 소비 응답")
@Getter
public class DashboardDailyResponseDto {

    @Schema(description = "일별 소비 목록")
    private final List<DailySpendingDto> daily;

    @Builder
    public DashboardDailyResponseDto(List<DailySpendingDto> daily) {
        this.daily = daily;
    }
}
