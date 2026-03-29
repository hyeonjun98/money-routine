package com.ssafy.moneyroutine.domain.dev.controller;

import com.ssafy.moneyroutine.domain.dev.dto.DevSeedResponseDto;
import com.ssafy.moneyroutine.domain.dev.service.DevSeedService;
import com.ssafy.moneyroutine.global.auth.UserDetailsImpl;
import com.ssafy.moneyroutine.global.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "개발용", description = "개발/테스트 전용 API (프로덕션 사용 금지)")
@Slf4j
@RestController
@RequestMapping("/api/v1/dev")
@RequiredArgsConstructor
public class DevSeedController {

    private final DevSeedService devSeedService;

    @Operation(summary = "테스트 데이터 시딩", description = "로그인한 사용자 계정에 계좌/카드/거래내역 6개월치 샘플 데이터를 생성합니다. reset=true 시 기존 seed 데이터를 삭제 후 재생성합니다.")
    @PostMapping("/seed")
    public ResponseEntity<ApiResponse<DevSeedResponseDto>> seed(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(defaultValue = "false") boolean reset) {

        log.debug("시딩 요청: memberId={}, reset={}", userDetails.getMemberId(), reset);
        DevSeedResponseDto response = devSeedService.seed(userDetails.getMemberId(), reset);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
