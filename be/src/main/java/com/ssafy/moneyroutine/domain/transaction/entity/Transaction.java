package com.ssafy.moneyroutine.domain.transaction.entity;

import com.ssafy.moneyroutine.domain.member.entity.Member;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "transaction",
    indexes = {
        @Index(name = "idx_transaction_member_date", columnList = "member_id, transaction_date DESC"),
        @Index(name = "idx_transaction_member_category", columnList = "member_id, category_id"),
    },
    uniqueConstraints = @UniqueConstraint(
        name = "idx_transaction_unique",
        columnNames = {"member_id", "transaction_unique_no"}
    )
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(name = "transaction_unique_no", nullable = false, length = 50)
    private String transactionUniqueNo; // SSAFY 거래고유번호

    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", nullable = false, length = 10)
    private SourceType sourceType; // CARD or ACCOUNT

    @Column(name = "source_id", nullable = false, length = 50)
    private String sourceId; // 카드번호 or 계좌번호

    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate;

    @Column(name = "transaction_time")
    private LocalTime transactionTime;

    @Column(name = "transaction_type", length = 10)
    private String transactionType; // 입금/출금 (계좌), 결제 (카드)

    @Column(name = "amount", nullable = false)
    private Long amount;

    @Column(name = "merchant_name", length = 200)
    private String merchantName;

    @Column(name = "category_id", length = 50)
    private String categoryId; // SSAFY 카테고리

    @Column(name = "sub_category", length = 100)
    private String subCategory; // 세부 분류 (merchantName 기반)

    @Column(name = "memo", length = 255)
    private String memo;

    @Column(name = "discount_amount")
    private Long discountAmount;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Builder
    public Transaction(Member member, String transactionUniqueNo, SourceType sourceType,
                       String sourceId, LocalDate transactionDate, LocalTime transactionTime,
                       String transactionType, Long amount, String merchantName,
                       String categoryId, Long discountAmount) {
        this.member = member;
        this.transactionUniqueNo = transactionUniqueNo;
        this.sourceType = sourceType;
        this.sourceId = sourceId;
        this.transactionDate = transactionDate;
        this.transactionTime = transactionTime;
        this.transactionType = transactionType;
        this.amount = amount;
        this.merchantName = merchantName;
        this.categoryId = categoryId;
        this.discountAmount = discountAmount;
    }
}
