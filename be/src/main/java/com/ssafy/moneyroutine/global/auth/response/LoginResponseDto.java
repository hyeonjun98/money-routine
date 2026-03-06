package com.ssafy.moneyroutine.global.auth.response;

public record LoginResponseDto(
    String accessToken,
    Long memberId,
    String email,
    String nickname
) {}
