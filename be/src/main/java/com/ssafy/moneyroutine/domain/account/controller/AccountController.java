package com.ssafy.moneyroutine.domain.account.controller;

import com.ssafy.moneyroutine.domain.account.dto.response.AccountResponseDto;
import com.ssafy.moneyroutine.domain.account.service.AccountService;
import com.ssafy.moneyroutine.global.auth.UserDetailsImpl;
import com.ssafy.moneyroutine.global.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "계좌", description = "연동 계좌 조회 API")
@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @Operation(summary = "연동 계좌 목록 조회")
    @GetMapping
    public ResponseEntity<ApiResponse<List<AccountResponseDto>>> getAccounts(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {

        List<AccountResponseDto> accounts = accountService.getAccounts(userDetails.getMemberId());
        return ResponseEntity.ok(ApiResponse.success(accounts));
    }
}
