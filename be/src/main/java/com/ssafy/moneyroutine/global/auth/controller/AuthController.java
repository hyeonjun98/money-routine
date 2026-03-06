package com.ssafy.moneyroutine.global.auth.controller;

import com.ssafy.moneyroutine.domain.member.service.MemberService;
import com.ssafy.moneyroutine.global.auth.UserDetailsImpl;
import com.ssafy.moneyroutine.global.auth.request.RefreshTokenRequestDto;
import com.ssafy.moneyroutine.global.auth.request.SignupRequestDto;
import com.ssafy.moneyroutine.global.auth.response.AccessTokenResponseDto;
import com.ssafy.moneyroutine.global.auth.response.EmailCheckResponseDto;
import com.ssafy.moneyroutine.global.auth.response.LoginResponseDto;
import com.ssafy.moneyroutine.global.auth.response.NicknameCheckResponseDto;
import com.ssafy.moneyroutine.global.auth.service.AuthService;
import com.ssafy.moneyroutine.global.common.ApiResponse;
import com.ssafy.moneyroutine.global.error.ErrorCode;
import com.ssafy.moneyroutine.global.error.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final MemberService memberService;

    // Refresh Token으로 Access Token 재발급
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AccessTokenResponseDto>> refresh(@Valid @RequestBody RefreshTokenRequestDto requestDto) {
        String accessToken = authService.refreshAccessToken(requestDto.getRefreshToken());

        return ResponseEntity
            .ok(ApiResponse.success(new AccessTokenResponseDto(accessToken)));
    }

    // 로그아웃
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@AuthenticationPrincipal UserDetailsImpl userDetails, HttpServletRequest request) {
        String email = userDetails.getUsername();

        // Authorization 헤더에서 Access Token 추출
        String authorizationHeader = request.getHeader("Authorization");
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new BusinessException(ErrorCode.NOT_FOUND_AUTHORIZATION_HEADER);
        }

        String accessToken = authorizationHeader.substring(7);

        // 로그아웃 처리
        authService.logout(email, accessToken);

        return ResponseEntity.ok(ApiResponse.successWithoutData());
    }

    // 회원가입
    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<LoginResponseDto>> signup(@Valid @RequestBody SignupRequestDto request) {
        LoginResponseDto response = memberService.signup(request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(response));
    }

    // 이메일 중복 확인
    @GetMapping("/email/check")
    public ResponseEntity<ApiResponse<EmailCheckResponseDto>> checkEmail(@RequestParam String email) {
        EmailCheckResponseDto response = memberService.checkEmailExists(email);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    // 닉네임 중복 확인
    @GetMapping("/nickname/check")
    public ResponseEntity<ApiResponse<NicknameCheckResponseDto>> checkNickname(@RequestParam String nickname) {
        NicknameCheckResponseDto response = memberService.checkNicknameExists(nickname);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    // 회원 탈퇴
    @DeleteMapping("/delete")
    public ResponseEntity<ApiResponse<Void>> deleteMember(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        memberService.deleteMember(userDetails.getMember().getId());
        return ResponseEntity.ok(ApiResponse.successWithoutData());
    }
}
