package com.ssafy.moneyroutine.domain.dashboard.controller;

import com.ssafy.moneyroutine.domain.dashboard.dto.response.DashboardDailyResponseDto;
import com.ssafy.moneyroutine.domain.dashboard.dto.response.DashboardHourlyResponseDto;
import com.ssafy.moneyroutine.domain.dashboard.dto.response.DashboardSummaryResponseDto;
import com.ssafy.moneyroutine.domain.dashboard.dto.response.DashboardTransactionResponseDto;
import com.ssafy.moneyroutine.domain.dashboard.dto.response.DashboardTrendsResponseDto;
import com.ssafy.moneyroutine.domain.dashboard.service.DashboardService;
import com.ssafy.moneyroutine.global.auth.UserDetailsImpl;
import com.ssafy.moneyroutine.global.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "대시보드", description = "소비 대시보드 API")
@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @Operation(summary = "월간 소비 요약", description = "카테고리별 집계, 전월 대비 변화율 포함")
    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<DashboardSummaryResponseDto>> getSummary(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @Parameter(description = "대상 월 (YYYY-MM)", example = "2026-02")
            @RequestParam String month) {

        DashboardSummaryResponseDto response = dashboardService.getSummary(
                userDetails.getMemberId(), month);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "월간 거래내역 조회", description = "카테고리 필터 및 페이지네이션 지원")
    @GetMapping("/transactions")
    public ResponseEntity<ApiResponse<DashboardTransactionResponseDto>> getTransactions(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @Parameter(description = "대상 월 (YYYY-MM)", example = "2026-02")
            @RequestParam String month,
            @Parameter(description = "카테고리 필터 (생략 또는 all이면 전체)")
            @RequestParam(required = false, defaultValue = "all") String category,
            @Parameter(description = "페이지 (1부터 시작)")
            @RequestParam(required = false, defaultValue = "1") int page,
            @Parameter(description = "페이지 크기")
            @RequestParam(required = false, defaultValue = "20") int size) {

        DashboardTransactionResponseDto response = dashboardService.getTransactions(
                userDetails.getMemberId(), month, category, page, size);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "월별 소비 추이", description = "최근 N개월 월별 합계")
    @GetMapping("/trends")
    public ResponseEntity<ApiResponse<DashboardTrendsResponseDto>> getTrends(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @Parameter(description = "조회 개월 수")
            @RequestParam(required = false, defaultValue = "6") int months) {

        DashboardTrendsResponseDto response = dashboardService.getTrends(
                userDetails.getMemberId(), months);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "일별 소비 데이터", description = "달력 뷰용 일별 집계")
    @GetMapping("/daily")
    public ResponseEntity<ApiResponse<DashboardDailyResponseDto>> getDaily(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @Parameter(description = "대상 월 (YYYY-MM)", example = "2026-02")
            @RequestParam String month) {

        DashboardDailyResponseDto response = dashboardService.getDaily(
                userDetails.getMemberId(), month);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "시간대별 소비 분포", description = "0~23시 소비 금액 및 건수")
    @GetMapping("/hourly")
    public ResponseEntity<ApiResponse<DashboardHourlyResponseDto>> getHourly(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @Parameter(description = "대상 월 (YYYY-MM)", example = "2026-02")
            @RequestParam String month) {

        DashboardHourlyResponseDto response = dashboardService.getHourly(
                userDetails.getMemberId(), month);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
