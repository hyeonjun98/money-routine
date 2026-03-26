package com.ssafy.moneyroutine.domain.account.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Schema(description = "계좌 연결 요청")
@Getter
@NoArgsConstructor
public class LinkAccountRequestDto {

    @Schema(description = "연결할 SSAFY 계좌번호")
    @NotBlank
    private String accountNo;
}
