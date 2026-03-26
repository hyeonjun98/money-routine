package com.ssafy.moneyroutine.domain.card.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Schema(description = "연결 가능한 SSAFY 카드")
@Getter
public class AvailableCardDto {

    @Schema(description = "카드번호 (전체, 연결 요청 시 사용)")
    private final String cardNo;

    @Schema(description = "카드명")
    private final String cardName;

    @Schema(description = "카드사명")
    private final String cardIssuerName;

    @Schema(description = "만료일")
    private final String cardExpiryDate;

    @Builder
    public AvailableCardDto(String cardNo, String cardName,
                             String cardIssuerName, String cardExpiryDate) {
        this.cardNo = cardNo;
        this.cardName = cardName;
        this.cardIssuerName = cardIssuerName;
        this.cardExpiryDate = cardExpiryDate;
    }
}
