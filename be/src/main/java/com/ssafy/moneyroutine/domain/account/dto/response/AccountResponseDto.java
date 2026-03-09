package com.ssafy.moneyroutine.domain.account.dto.response;

import com.ssafy.moneyroutine.domain.account.entity.Account;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Schema(description = "계좌 정보")
@Getter
public class AccountResponseDto {

    @Schema(description = "계좌 ID")
    private final Long id;

    @Schema(description = "계좌번호")
    private final String accountNo;

    @Schema(description = "은행코드")
    private final String bankCode;

    @Schema(description = "은행명")
    private final String bankName;

    @Schema(description = "상품명")
    private final String accountName;

    @Schema(description = "잔액")
    private final Long balance;

    @Schema(description = "마지막 동기화 시각")
    private final LocalDateTime lastSyncedAt;

    @Builder
    public AccountResponseDto(Long id, String accountNo, String bankCode, String bankName,
                               String accountName, Long balance, LocalDateTime lastSyncedAt) {
        this.id = id;
        this.accountNo = accountNo;
        this.bankCode = bankCode;
        this.bankName = bankName;
        this.accountName = accountName;
        this.balance = balance;
        this.lastSyncedAt = lastSyncedAt;
    }

    public static AccountResponseDto from(Account account) {
        return AccountResponseDto.builder()
                .id(account.getId())
                .accountNo(account.getAccountNo())
                .bankCode(account.getBankCode())
                .bankName(account.getBankName())
                .accountName(account.getAccountName())
                .balance(account.getAccountBalance())
                .lastSyncedAt(account.getLastSyncedAt())
                .build();
    }
}
