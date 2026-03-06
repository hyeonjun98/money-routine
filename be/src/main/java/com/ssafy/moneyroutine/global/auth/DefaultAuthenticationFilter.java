package com.ssafy.moneyroutine.global.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.moneyroutine.global.auth.jwt.JwtUtil;
import com.ssafy.moneyroutine.global.auth.request.LoginRequestDto;
import com.ssafy.moneyroutine.global.auth.service.RefreshTokenService;
import com.ssafy.moneyroutine.global.common.ApiResponse;
import com.ssafy.moneyroutine.global.error.ErrorCode;
import com.ssafy.moneyroutine.global.error.exception.BusinessException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import com.ssafy.moneyroutine.global.auth.response.LoginResponseDto;
import com.ssafy.moneyroutine.domain.member.entity.Member;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

@Slf4j
public class DefaultAuthenticationFilter extends AbstractAuthenticationProcessingFilter {

	private static final RequestMatcher DEFAULT_REQUEST_MATCHER =
		PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/api/v1/auth/login");

	private final AuthenticationManager authenticationManager;
	private final JwtUtil jwtUtil;
	private final RefreshTokenService refreshTokenService;
	private final ObjectMapper objectMapper;

	public DefaultAuthenticationFilter(AuthenticationManager authenticationManager, JwtUtil jwtUtil,
		RefreshTokenService refreshTokenService, ObjectMapper objectMapper) {
		super(DEFAULT_REQUEST_MATCHER);
		this.authenticationManager = authenticationManager;
		this.jwtUtil = jwtUtil;
		this.refreshTokenService = refreshTokenService;
		this.objectMapper = objectMapper;
	}

	@Override
	public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
		throws AuthenticationException, IOException {

		LoginRequestDto loginDto = objectMapper.readValue(request.getInputStream(), LoginRequestDto.class);
		log.info("로그인 시도 이메일: {}", loginDto.email());

		UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
			loginDto.email(),
			loginDto.password()
		);

		return authenticationManager.authenticate(authenticationToken);
	}

	@Override
	protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response, FilterChain chain,
		Authentication authResult)
		throws IOException, ServletException {

		UserDetailsImpl userDetails = (UserDetailsImpl)authResult.getPrincipal();
		String email = userDetails.getUsername();

		// Access Token, Refresh Token 발급
		String accessToken = jwtUtil.generateAccessToken(userDetails);
		String refreshToken = jwtUtil.generateRefreshToken(userDetails);

		// Refresh Token을 Redis에 저장
		refreshTokenService.saveRefreshToken(email, refreshToken);

		// Set-Cookie로 Refresh Token 설정
		ResponseCookie cookie = ResponseCookie.from("refresh_token", refreshToken)
				.httpOnly(true)
				.secure(true)
				.path("/")
				.maxAge(Duration.ofSeconds(jwtUtil.getRefreshTokenExpireSeconds()))
				.sameSite("Strict")
				.build();
		response.setHeader(HttpHeaders.SET_COOKIE, cookie.toString());

		// 응답 본문에 Access Token + 사용자 정보 추가
		Member member = userDetails.getMember();
		LoginResponseDto loginResponse = new LoginResponseDto(accessToken, member.getId(), email, member.getNickname());
		ApiResponse<LoginResponseDto> successResponse = ApiResponse.success(loginResponse);
		objectMapper.writeValue(response.getWriter(), successResponse);
	}

	@Override
	protected void unsuccessfulAuthentication(HttpServletRequest request, HttpServletResponse response, AuthenticationException failed) throws IOException, ServletException {
		response.setContentType("application/json;charset=UTF-8");
		response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

		ApiResponse<Object> failResponse = ApiResponse.fail(new BusinessException(ErrorCode.FAILURE_LOGIN));
		objectMapper.writeValue(response.getWriter(), failResponse);
	}


}
