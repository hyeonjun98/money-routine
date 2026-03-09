package com.ssafy.moneyroutine.domain.diagnosis.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "diagnosis_pattern",
    indexes = @Index(name = "idx_diagnosis_pattern_diagnosis", columnList = "diagnosis_id"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DiagnosisPattern {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "diagnosis_id", nullable = false)
    private DiagnosisResult diagnosisResult;

    @Column(name = "pattern_type", nullable = false, length = 50)
    private String patternType; // TIME, CATEGORY, FREQUENCY, AMOUNT

    @Column(name = "pattern_name", nullable = false, length = 100)
    private String patternName;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "evidence_data", columnDefinition = "TEXT")
    private String evidenceData; // JSON 문자열

    @Column(name = "severity", length = 20)
    private String severity; // LOW, MEDIUM, HIGH

    @Builder
    public DiagnosisPattern(DiagnosisResult diagnosisResult, String patternType,
                            String patternName, String description,
                            String evidenceData, String severity) {
        this.diagnosisResult = diagnosisResult;
        this.patternType = patternType;
        this.patternName = patternName;
        this.description = description;
        this.evidenceData = evidenceData;
        this.severity = severity;
    }
}
