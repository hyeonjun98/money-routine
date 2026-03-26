package com.ssafy.moneyroutine.domain.account.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Schema(description = "연결 가능한 SSAFY 계좌")
@Getter
public class AvailableAccountDto {

    @Schema(description = "계좌번호")
    private final String accountNo;

    @Schema(description = "은행코드")
    private final String bankCode;

    @Schema(description = "은행명")
    private final String bankName;

    @Schema(description = "계좌 상품명")
    private final String accountName;

    @Schema(description = "잔액")
    private final Long balance;

    @Builder
    public AvailableAccountDto(String accountNo, String bankCode, String bankName,
                                String accountName, Long balance) {
        this.accountNo = accountNo;
        this.bankCode = bankCode;
        this.bankName = bankName;
        this.accountName = accountName;
        this.balance = balance;
    }
}
