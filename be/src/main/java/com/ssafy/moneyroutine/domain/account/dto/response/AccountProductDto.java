package com.ssafy.moneyroutine.domain.account.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Schema(description = "계좌 상품 정보")
@Getter
public class AccountProductDto {

    @Schema(description = "계좌 상품 고유번호")
    private final String accountTypeUniqueNo;

    @Schema(description = "은행코드")
    private final String bankCode;

    @Schema(description = "은행명")
    private final String bankName;

    @Schema(description = "계좌 상품명")
    private final String accountTypeName;

    @Builder
    public AccountProductDto(String accountTypeUniqueNo, String bankCode,
                              String bankName, String accountTypeName) {
        this.accountTypeUniqueNo = accountTypeUniqueNo;
        this.bankCode = bankCode;
        this.bankName = bankName;
        this.accountTypeName = accountTypeName;
    }
}
