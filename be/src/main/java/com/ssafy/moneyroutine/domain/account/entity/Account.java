package com.ssafy.moneyroutine.domain.account.entity;

import com.ssafy.moneyroutine.domain.member.entity.Member;
import com.ssafy.moneyroutine.global.utils.BaseTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "account",
    indexes = @Index(name = "idx_account_member_id", columnList = "member_id"),
    uniqueConstraints = @UniqueConstraint(name = "idx_account_member_account_no", columnNames = {"member_id", "account_no"})
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Account extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(name = "account_no", nullable = false, length = 50)
    private String accountNo; // SSAFY 계좌번호

    @Column(name = "bank_code", nullable = false, length = 10)
    private String bankCode;

    @Column(name = "bank_name", length = 50)
    private String bankName;

    @Column(name = "account_name", length = 100)
    private String accountName;

    @Column(name = "account_balance")
    private Long accountBalance;

    @Column(name = "last_synced_at")
    private LocalDateTime lastSyncedAt;

    @Builder
    public Account(Member member, String accountNo, String bankCode, String bankName,
                   String accountName, Long accountBalance) {
        this.member = member;
        this.accountNo = accountNo;
        this.bankCode = bankCode;
        this.bankName = bankName;
        this.accountName = accountName;
        this.accountBalance = accountBalance;
    }

    public void syncBalance(Long balance) {
        this.accountBalance = balance;
        this.lastSyncedAt = LocalDateTime.now();
    }
}
