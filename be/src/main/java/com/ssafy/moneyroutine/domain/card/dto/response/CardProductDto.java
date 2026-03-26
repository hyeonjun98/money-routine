package com.ssafy.moneyroutine.domain.card.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Schema(description = "카드 상품 정보")
@Getter
public class CardProductDto {

    @Schema(description = "카드 상품 고유번호")
    private final String cardUniqueNo;

    @Schema(description = "카드명")
    private final String cardName;

    @Schema(description = "카드사명")
    private final String cardIssuerName;

    @Schema(description = "카드 설명")
    private final String cardDescription;

    @Builder
    public CardProductDto(String cardUniqueNo, String cardName,
                          String cardIssuerName, String cardDescription) {
        this.cardUniqueNo = cardUniqueNo;
        this.cardName = cardName;
        this.cardIssuerName = cardIssuerName;
        this.cardDescription = cardDescription;
    }
}
