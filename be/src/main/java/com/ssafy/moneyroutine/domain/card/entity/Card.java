package com.ssafy.moneyroutine.domain.card.entity;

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
@Table(name = "card",
    indexes = @Index(name = "idx_card_member_id", columnList = "member_id"),
    uniqueConstraints = @UniqueConstraint(name = "idx_card_member_card_no", columnNames = {"member_id", "card_no"})
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Card extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(name = "card_no", nullable = false, length = 50)
    private String cardNo; // SSAFY 카드번호

    @Column(name = "cvc", length = 10)
    private String cvc; // 카드보안코드 (결제내역 조회 시 필요)

    @Column(name = "card_name", length = 100)
    private String cardName;

    @Column(name = "card_issuer", length = 50)
    private String cardIssuer;

    @Column(name = "withdrawal_account_no", length = 50)
    private String withdrawalAccountNo; // 결제 계좌

    @Column(name = "card_expiry_date", length = 10)
    private String cardExpiryDate;

    @Column(name = "last_synced_at")
    private LocalDateTime lastSyncedAt;

    @Builder
    public Card(Member member, String cardNo, String cvc, String cardName, String cardIssuer,
                String withdrawalAccountNo, String cardExpiryDate) {
        this.member = member;
        this.cardNo = cardNo;
        this.cvc = cvc;
        this.cardName = cardName;
        this.cardIssuer = cardIssuer;
        this.withdrawalAccountNo = withdrawalAccountNo;
        this.cardExpiryDate = cardExpiryDate;
    }

    public void updateSyncedAt() {
        this.lastSyncedAt = LocalDateTime.now();
    }
}
