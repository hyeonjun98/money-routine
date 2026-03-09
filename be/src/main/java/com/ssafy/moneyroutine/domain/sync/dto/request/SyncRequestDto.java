package com.ssafy.moneyroutine.domain.sync.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Schema(description = "거래내역 동기화 요청")
@Getter
@NoArgsConstructor
public class SyncRequestDto {

    @Schema(description = "조회 시작일", example = "2026-01-01")
    @NotNull(message = "시작일은 필수입니다.")
    private LocalDate startDate;

    @Schema(description = "조회 종료일", example = "2026-03-04")
    @NotNull(message = "종료일은 필수입니다.")
    private LocalDate endDate;
}
