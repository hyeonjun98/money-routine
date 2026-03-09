package com.ssafy.moneyroutine.domain.card.dto.response;

import com.ssafy.moneyroutine.domain.card.entity.Card;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Schema(description = "카드 정보")
@Getter
public class CardResponseDto {

    @Schema(description = "카드 ID")
    private final Long id;

    @Schema(description = "카드번호 (마스킹)")
    private final String cardNo;

    @Schema(description = "카드명")
    private final String cardName;

    @Schema(description = "카드사")
    private final String cardIssuer;

    @Schema(description = "만료일 (YYYYMMDD)")
    private final String expiryDate;

    @Schema(description = "마지막 동기화 시각")
    private final LocalDateTime lastSyncedAt;

    @Builder
    public CardResponseDto(Long id, String cardNo, String cardName,
                           String cardIssuer, String expiryDate, LocalDateTime lastSyncedAt) {
        this.id = id;
        this.cardNo = cardNo;
        this.cardName = cardName;
        this.cardIssuer = cardIssuer;
        this.expiryDate = expiryDate;
        this.lastSyncedAt = lastSyncedAt;
    }

    public static CardResponseDto from(Card card) {
        return CardResponseDto.builder()
                .id(card.getId())
                .cardNo(maskCardNo(card.getCardNo()))
                .cardName(card.getCardName())
                .cardIssuer(card.getCardIssuer())
                .expiryDate(card.getCardExpiryDate())
                .lastSyncedAt(card.getLastSyncedAt())
                .build();
    }

    private static String maskCardNo(String cardNo) {
        if (cardNo == null || cardNo.length() < 8) return cardNo;
        return cardNo.substring(0, 4) + "-****-****-" + cardNo.substring(cardNo.length() - 4);
    }
}
