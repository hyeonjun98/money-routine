package com.ssafy.moneyroutine.domain.autopsy.controller;

import com.ssafy.moneyroutine.domain.autopsy.dto.response.AutopsyResponseDto;
import com.ssafy.moneyroutine.domain.autopsy.service.AutopsyService;
import com.ssafy.moneyroutine.global.auth.UserDetailsImpl;
import com.ssafy.moneyroutine.global.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "소비 부검 리포트", description = "월간 소비 포렌식 분석 보고서 API")
@RestController
@RequestMapping("/api/v1/autopsy")
@RequiredArgsConstructor
public class AutopsyController {

    private final AutopsyService autopsyService;

    @Operation(summary = "소비 부검 리포트 생성", description = "특정 월(YYYY-MM)의 소비 부검 리포트를 생성합니다.")
    @PostMapping
    public ResponseEntity<ApiResponse<AutopsyResponseDto>> autopsy(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @Parameter(description = "분석 대상 월 (YYYY-MM)", example = "2026-02")
            @RequestParam String month) {

        String[] parts = month.split("-");
        int year = Integer.parseInt(parts[0]);
        int mon = Integer.parseInt(parts[1]);

        AutopsyResponseDto response = autopsyService.autopsy(userDetails.getMemberId(), year, mon);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "부검 리포트 목록 조회", description = "모든 소비 부검 리포트를 최신순으로 반환합니다.")
    @GetMapping("/list")
    public ResponseEntity<ApiResponse<List<AutopsyResponseDto>>> getList(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {

        List<AutopsyResponseDto> response = autopsyService.getList(userDetails.getMemberId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "특정 월 부검 리포트 조회", description = "year/month로 특정 월 리포트를 조회합니다.")
    @GetMapping("/{year}/{month}")
    public ResponseEntity<ApiResponse<AutopsyResponseDto>> getReport(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @Parameter(description = "연도", example = "2026") @PathVariable int year,
            @Parameter(description = "월", example = "2") @PathVariable int month) {

        AutopsyResponseDto response = autopsyService.getReport(userDetails.getMemberId(), year, month);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
