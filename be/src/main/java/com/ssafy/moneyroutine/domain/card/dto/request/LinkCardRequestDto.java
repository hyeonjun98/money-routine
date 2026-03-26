package com.ssafy.moneyroutine.domain.card.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Schema(description = "카드 연결 요청")
@Getter
@NoArgsConstructor
public class LinkCardRequestDto {

    @Schema(description = "연결할 SSAFY 카드번호")
    @NotBlank
    private String cardNo;
}
