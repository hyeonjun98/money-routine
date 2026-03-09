package com.ssafy.moneyroutine.domain.sync.controller;

import com.ssafy.moneyroutine.domain.sync.dto.request.SyncRequestDto;
import com.ssafy.moneyroutine.domain.sync.dto.response.SyncResponseDto;
import com.ssafy.moneyroutine.domain.sync.service.SyncService;
import com.ssafy.moneyroutine.global.auth.UserDetailsImpl;
import com.ssafy.moneyroutine.global.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "동기화", description = "SSAFY 금융망 → DB 거래내역 동기화 API")
@RestController
@RequestMapping("/api/v1/sync")
@RequiredArgsConstructor
public class SyncController {

    private final SyncService syncService;

    @Operation(summary = "거래내역 동기화", description = "SSAFY 금융망에서 계좌/카드 거래내역을 가져와 DB에 저장합니다.")
    @PostMapping
    public ResponseEntity<ApiResponse<SyncResponseDto>> sync(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @Valid @RequestBody SyncRequestDto request) {

        SyncResponseDto response = syncService.syncAll(userDetails.getMemberId(), request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
