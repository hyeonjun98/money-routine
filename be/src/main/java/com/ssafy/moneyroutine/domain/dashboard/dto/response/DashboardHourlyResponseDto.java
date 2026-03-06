package com.ssafy.moneyroutine.domain.dashboard.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Schema(description = "시간대별 소비 응답")
@Getter
public class DashboardHourlyResponseDto {

    @Schema(description = "시간대별 소비 목록 (0~23시)")
    private final List<HourlySpendingDto> hourly;

    @Builder
    public DashboardHourlyResponseDto(List<HourlySpendingDto> hourly) {
        this.hourly = hourly;
    }
}
