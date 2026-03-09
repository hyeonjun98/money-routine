package com.ssafy.moneyroutine.domain.dashboard.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Schema(description = "월별 소비 추이 응답")
@Getter
public class DashboardTrendsResponseDto {

    @Schema(description = "월별 소비 추이")
    private final List<MonthlyTrendDto> trends;

    @Builder
    public DashboardTrendsResponseDto(List<MonthlyTrendDto> trends) {
        this.trends = trends;
    }
}
