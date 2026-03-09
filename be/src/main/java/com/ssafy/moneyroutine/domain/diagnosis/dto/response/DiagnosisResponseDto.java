package com.ssafy.moneyroutine.domain.diagnosis.dto.response;

import com.ssafy.moneyroutine.domain.diagnosis.entity.DiagnosisResult;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DiagnosisResponseDto {

    private Long id;
    private String status;
    private String typeName;
    private String typeDescription;
    private String analysisSummary;
    private String improvementSuggestions;
    private LocalDate dataPeriodStart;
    private LocalDate dataPeriodEnd;
    private Integer transactionCount;
    private LocalDateTime createdAt;
    private List<DiagnosisPatternDto> patterns;

    public static DiagnosisResponseDto from(DiagnosisResult result, List<DiagnosisPatternDto> patterns) {
        return DiagnosisResponseDto.builder()
                .id(result.getId())
                .status(result.getStatus().name())
                .typeName(result.getTypeName())
                .typeDescription(result.getTypeDescription())
                .analysisSummary(result.getAnalysisSummary())
                .improvementSuggestions(result.getImprovementSuggestions())
                .dataPeriodStart(result.getDataPeriodStart())
                .dataPeriodEnd(result.getDataPeriodEnd())
                .transactionCount(result.getTransactionCount())
                .createdAt(result.getCreatedAt())
                .patterns(patterns)
                .build();
    }
}
