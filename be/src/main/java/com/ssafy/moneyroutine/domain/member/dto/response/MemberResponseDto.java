package com.ssafy.moneyroutine.domain.member.dto.response;

public record MemberResponseDto(
	Long memberId,
	String email,
	String nickname,
	String profileUrl
) {}
