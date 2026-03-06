package com.ssafy.moneyroutine.domain.diagnosis.controller;

import com.ssafy.moneyroutine.domain.diagnosis.dto.response.DiagnosisResponseDto;
import com.ssafy.moneyroutine.domain.diagnosis.service.DiagnosisService;
import com.ssafy.moneyroutine.global.auth.UserDetailsImpl;
import com.ssafy.moneyroutine.global.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "소비 체질 진단", description = "소비 패턴 분석 및 유형 분류 API")
@RestController
@RequestMapping("/api/v1/diagnosis")
@RequiredArgsConstructor
public class DiagnosisController {

    private final DiagnosisService diagnosisService;

    @Operation(summary = "소비 체질 진단 실행", description = "최근 6개월 거래내역을 분석해 소비 유형을 진단합니다.")
    @PostMapping
    public ResponseEntity<ApiResponse<DiagnosisResponseDto>> diagnose(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {

        DiagnosisResponseDto response = diagnosisService.diagnose(userDetails.getMemberId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "최신 진단 결과 조회", description = "가장 최근 진단 결과를 반환합니다.")
    @GetMapping("/latest")
    public ResponseEntity<ApiResponse<DiagnosisResponseDto>> getLatest(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {

        DiagnosisResponseDto response = diagnosisService.getLatest(userDetails.getMemberId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "진단 이력 조회", description = "모든 진단 기록을 최신순으로 반환합니다.")
    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<DiagnosisResponseDto>>> getHistory(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {

        List<DiagnosisResponseDto> response = diagnosisService.getHistory(userDetails.getMemberId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
