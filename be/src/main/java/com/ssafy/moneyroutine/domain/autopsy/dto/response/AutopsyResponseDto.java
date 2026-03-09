package com.ssafy.moneyroutine.domain.autopsy.dto.response;

import com.ssafy.moneyroutine.domain.autopsy.entity.AutopsyReport;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AutopsyResponseDto {

    private Long id;
    private String status;
    private Integer targetYear;
    private Integer targetMonth;
    private Long totalSpent;
    private Integer transactionCount;
    private Long prevMonthSpent;
    private String caseSummary;
    private String suspectProfiles;
    private String timelineData;
    private String evidenceAnalysis;
    private String investigationResult;
    private String verdict;
    private LocalDateTime createdAt;

    public static AutopsyResponseDto from(AutopsyReport report) {
        return AutopsyResponseDto.builder()
                .id(report.getId())
                .status(report.getStatus().name())
                .targetYear(report.getTargetYear())
                .targetMonth(report.getTargetMonth())
                .totalSpent(report.getTotalSpent())
                .transactionCount(report.getTransactionCount())
                .prevMonthSpent(report.getPrevMonthSpent())
                .caseSummary(report.getCaseSummary())
                .suspectProfiles(report.getSuspectProfiles())
                .timelineData(report.getTimelineData())
                .evidenceAnalysis(report.getEvidenceAnalysis())
                .investigationResult(report.getInvestigationResult())
                .verdict(report.getVerdict())
                .createdAt(report.getCreatedAt())
                .build();
    }
}
