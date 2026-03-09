package com.ssafy.moneyroutine.domain.dev.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DevSeedResponseDto {
    private String accountNo;
    private String cardNo;
    private int transactionsCreated;
    private String message;
}
