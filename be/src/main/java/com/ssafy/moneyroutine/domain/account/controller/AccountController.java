package com.ssafy.moneyroutine.domain.account.controller;

import com.ssafy.moneyroutine.domain.account.dto.request.LinkAccountRequestDto;
import com.ssafy.moneyroutine.domain.account.dto.response.AccountResponseDto;
import com.ssafy.moneyroutine.domain.account.dto.response.AvailableAccountDto;
import com.ssafy.moneyroutine.domain.account.service.AccountService;
import com.ssafy.moneyroutine.global.auth.UserDetailsImpl;
import com.ssafy.moneyroutine.global.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "계좌", description = "연동 계좌 API")
@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @Operation(summary = "연결된 계좌 목록 조회")
    @GetMapping
    public ResponseEntity<ApiResponse<List<AccountResponseDto>>> getAccounts(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {

        return ResponseEntity.ok(ApiResponse.success(
                accountService.getAccounts(userDetails.getMemberId())));
    }

    @Operation(summary = "연결 가능한 계좌 목록 조회 (SSAFY에 있지만 아직 연결 안 된 계좌)")
    @GetMapping("/available")
    public ResponseEntity<ApiResponse<List<AvailableAccountDto>>> getAvailableAccounts(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {

        return ResponseEntity.ok(ApiResponse.success(
                accountService.getAvailableAccounts(userDetails.getMemberId())));
    }

    @Operation(summary = "계좌 연결 (SSAFY에 이미 있는 계좌를 서비스에 연결)")
    @PostMapping("/link")
    public ResponseEntity<ApiResponse<AccountResponseDto>> linkAccount(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @Valid @RequestBody LinkAccountRequestDto request) {

        AccountResponseDto account = accountService.linkAccount(userDetails.getMemberId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(account));
    }
}
