package com.ssafy.moneyroutine.domain.sync.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Schema(description = "거래내역 동기화 응답")
@Getter
public class SyncResponseDto {

    @Schema(description = "동기화된 총 거래 건수")
    private final int syncedTransactions;

    @Schema(description = "신규 저장된 거래 건수")
    private final int newTransactions;

    @Schema(description = "동기화 시각")
    private final LocalDateTime syncedAt;

    @Builder
    public SyncResponseDto(int syncedTransactions, int newTransactions, LocalDateTime syncedAt) {
        this.syncedTransactions = syncedTransactions;
        this.newTransactions = newTransactions;
        this.syncedAt = syncedAt;
    }
}
