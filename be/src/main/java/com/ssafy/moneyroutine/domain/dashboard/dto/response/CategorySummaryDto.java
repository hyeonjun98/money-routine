package com.ssafy.moneyroutine.domain.dashboard.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Schema(description = "카테고리별 소비 요약")
@Getter
public class CategorySummaryDto {

    @Schema(description = "카테고리 ID")
    private final String categoryId;

    @Schema(description = "카테고리명")
    private final String categoryName;

    @Schema(description = "소비 금액")
    private final Long amount;

    @Schema(description = "거래 건수")
    private final Long count;

    @Schema(description = "전체 대비 비율 (%)")
    private final Double percent;

    @Schema(description = "전월 소비 금액")
    private final Long prevMonthAmount;

    @Schema(description = "전월 대비 변화율 (%)")
    private final Double changePercent;

    @Builder
    public CategorySummaryDto(String categoryId, String categoryName, Long amount, Long count,
                               Double percent, Long prevMonthAmount, Double changePercent) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.amount = amount;
        this.count = count;
        this.percent = percent;
        this.prevMonthAmount = prevMonthAmount;
        this.changePercent = changePercent;
    }
}
