package com.ssafy.moneyroutine.domain.diagnosis.dto.response;

import com.ssafy.moneyroutine.domain.diagnosis.entity.DiagnosisPattern;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DiagnosisPatternDto {

    private Long id;
    private String patternType;
    private String patternName;
    private String description;
    private String evidenceData;
    private String severity;

    public static DiagnosisPatternDto from(DiagnosisPattern pattern) {
        return DiagnosisPatternDto.builder()
                .id(pattern.getId())
                .patternType(pattern.getPatternType())
                .patternName(pattern.getPatternName())
                .description(pattern.getDescription())
                .evidenceData(pattern.getEvidenceData())
                .severity(pattern.getSeverity())
                .build();
    }
}
