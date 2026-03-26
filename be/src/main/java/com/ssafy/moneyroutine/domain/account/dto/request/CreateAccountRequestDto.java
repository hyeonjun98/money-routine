package com.ssafy.moneyroutine.domain.account.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Schema(description = "계좌 생성 요청")
@Getter
@NoArgsConstructor
public class CreateAccountRequestDto {

    @Schema(description = "계좌 상품 고유번호")
    @NotBlank
    private String accountTypeUniqueNo;
}
