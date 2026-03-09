package com.ssafy.moneyroutine.domain.autopsy.entity;

import com.ssafy.moneyroutine.domain.member.entity.Member;
import com.ssafy.moneyroutine.global.utils.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "autopsy_report",
    indexes = @Index(name = "idx_autopsy_report_member", columnList = "member_id, created_at DESC"),
    uniqueConstraints = @UniqueConstraint(
        name = "idx_autopsy_report_member_month",
        columnNames = {"member_id", "target_year", "target_month"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AutopsyReport extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private AutopsyStatus status;

    @Column(name = "target_year", nullable = false)
    private Integer targetYear;

    @Column(name = "target_month", nullable = false)
    private Integer targetMonth;

    @Column(name = "total_spent")
    private Long totalSpent;

    @Column(name = "transaction_count")
    private Integer transactionCount;

    @Column(name = "prev_month_spent")
    private Long prevMonthSpent;

    @Column(name = "case_summary", columnDefinition = "TEXT")
    private String caseSummary;

    @Column(name = "suspect_profiles", columnDefinition = "TEXT")
    private String suspectProfiles; // JSON

    @Column(name = "timeline_data", columnDefinition = "TEXT")
    private String timelineData; // JSON

    @Column(name = "evidence_analysis", columnDefinition = "TEXT")
    private String evidenceAnalysis; // JSON

    @Column(name = "investigation_result", columnDefinition = "TEXT")
    private String investigationResult;

    @Column(name = "verdict", columnDefinition = "TEXT")
    private String verdict;

    @Builder
    public AutopsyReport(Member member, AutopsyStatus status,
                         Integer targetYear, Integer targetMonth,
                         Long totalSpent, Integer transactionCount, Long prevMonthSpent,
                         String suspectProfiles, String timelineData, String evidenceAnalysis) {
        this.member = member;
        this.status = status;
        this.targetYear = targetYear;
        this.targetMonth = targetMonth;
        this.totalSpent = totalSpent;
        this.transactionCount = transactionCount;
        this.prevMonthSpent = prevMonthSpent;
        this.suspectProfiles = suspectProfiles;
        this.timelineData = timelineData;
        this.evidenceAnalysis = evidenceAnalysis;
    }

    public void complete(String caseSummary, String investigationResult, String verdict) {
        this.caseSummary = caseSummary;
        this.investigationResult = investigationResult;
        this.verdict = verdict;
        this.status = AutopsyStatus.COMPLETED;
    }

    public void fail() {
        this.status = AutopsyStatus.FAILED;
    }
}
