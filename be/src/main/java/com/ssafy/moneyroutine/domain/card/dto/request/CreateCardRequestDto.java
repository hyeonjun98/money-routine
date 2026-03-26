package com.ssafy.moneyroutine.domain.card.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Schema(description = "카드 생성 요청")
@Getter
@NoArgsConstructor
public class CreateCardRequestDto {

    @Schema(description = "카드 상품 고유번호")
    @NotBlank
    private String cardUniqueNo;

    @Schema(description = "결제 계좌번호")
    @NotBlank
    private String withdrawalAccountNo;
}
