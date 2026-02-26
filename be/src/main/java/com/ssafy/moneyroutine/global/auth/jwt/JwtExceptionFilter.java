package com.ssafy.moneyroutine.global.auth.jwt;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.moneyroutine.global.common.ApiResponse;
import com.ssafy.moneyroutine.global.error.ErrorCode;
import com.ssafy.moneyroutine.global.error.exception.BusinessException;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.filter.OncePerRequestFilter;

@Slf4j
@RequiredArgsConstructor
public class JwtExceptionFilter extends OncePerRequestFilter {

	private final ObjectMapper objectMapper;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
		try {
			filterChain.doFilter(request, response);
		} catch (ExpiredJwtException e) {
			setErrorResponse(response, ErrorCode.EXPIRED_TOKEN_ERROR);
		} catch (MalformedJwtException e) {
			setErrorResponse(response, ErrorCode.TOKEN_MALFORMED_ERROR);
		} catch (UnsupportedJwtException e) {
			setErrorResponse(response, ErrorCode.TOKEN_UNSUPPORTED_ERROR);
		} catch (BusinessException e) {
			setErrorResponse(response, e.getErrorCode());
		} catch (IllegalArgumentException e) {
			setErrorResponse(response, ErrorCode.TOKEN_TYPE_ERROR);
		} catch (Exception e) {
			log.error("JWT 필터 처리 중 알 수 없는 예외 발생: {}", e.getMessage(), e);
			setErrorResponse(response, ErrorCode.TOKEN_UNKNOWN_ERROR);
		}
	}

	private void setErrorResponse(HttpServletResponse response, ErrorCode errorCode) throws IOException {
		response.setContentType("application/json;charset=UTF-8");
		response.setStatus(errorCode.getHttpStatus().value());

		ApiResponse<Object> failResponse = ApiResponse.fail(new BusinessException(errorCode));
		objectMapper.writeValue(response.getWriter(), failResponse);
	}
}
