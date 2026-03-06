package com.ssafy.moneyroutine.domain.dashboard.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Schema(description = "월간 소비 요약")
@Getter
public class DashboardSummaryResponseDto {

    @Schema(description = "대상 월 (YYYY-MM)")
    private final String month;

    @Schema(description = "총 소비 금액")
    private final Long totalSpent;

    @Schema(description = "전월 소비 금액")
    private final Long prevMonthSpent;

    @Schema(description = "전월 대비 변화율 (%)")
    private final Double changePercent;

    @Schema(description = "거래 건수")
    private final Long transactionCount;

    @Schema(description = "최다 소비 카테고리")
    private final CategorySummaryDto topCategory;

    @Schema(description = "카테고리별 소비 요약")
    private final List<CategorySummaryDto> categorySummary;

    @Builder
    public DashboardSummaryResponseDto(String month, Long totalSpent, Long prevMonthSpent,
                                       Double changePercent, Long transactionCount,
                                       CategorySummaryDto topCategory,
                                       List<CategorySummaryDto> categorySummary) {
        this.month = month;
        this.totalSpent = totalSpent;
        this.prevMonthSpent = prevMonthSpent;
        this.changePercent = changePercent;
        this.transactionCount = transactionCount;
        this.topCategory = topCategory;
        this.categorySummary = categorySummary;
    }
}
