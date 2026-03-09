package com.ssafy.moneyroutine.domain.diagnosis.entity;

import com.ssafy.moneyroutine.domain.member.entity.Member;
import com.ssafy.moneyroutine.global.utils.BaseTimeEntity;
import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "diagnosis_result",
    indexes = @Index(name = "idx_diagnosis_result_member", columnList = "member_id, created_at DESC"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DiagnosisResult extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private DiagnosisStatus status;

    @Column(name = "type_name", length = 100)
    private String typeName;

    @Column(name = "type_description", columnDefinition = "TEXT")
    private String typeDescription;

    @Column(name = "analysis_summary", columnDefinition = "TEXT")
    private String analysisSummary;

    @Column(name = "improvement_suggestions", columnDefinition = "TEXT")
    private String improvementSuggestions; // JSON 배열 문자열

    @Column(name = "data_period_start")
    private LocalDate dataPeriodStart;

    @Column(name = "data_period_end")
    private LocalDate dataPeriodEnd;

    @Column(name = "transaction_count")
    private Integer transactionCount;

    @Builder
    public DiagnosisResult(Member member, DiagnosisStatus status,
                           LocalDate dataPeriodStart, LocalDate dataPeriodEnd,
                           Integer transactionCount) {
        this.member = member;
        this.status = status;
        this.dataPeriodStart = dataPeriodStart;
        this.dataPeriodEnd = dataPeriodEnd;
        this.transactionCount = transactionCount;
    }

    public void complete(String typeName, String typeDescription,
                         String analysisSummary, String improvementSuggestions) {
        this.typeName = typeName;
        this.typeDescription = typeDescription;
        this.analysisSummary = analysisSummary;
        this.improvementSuggestions = improvementSuggestions;
        this.status = DiagnosisStatus.COMPLETED;
    }

    public void fail() {
        this.status = DiagnosisStatus.FAILED;
    }
}
