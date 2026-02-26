package com.ssafy.moneyroutine.domain.member.mapper;

import com.ssafy.moneyroutine.domain.member.dto.response.MemberResponseDto;
import com.ssafy.moneyroutine.domain.member.entity.Member;
import org.springframework.stereotype.Component;

@Component
public class MemberMapper {

	public MemberResponseDto toResponseDto(Member member) {
		return new MemberResponseDto(
			member.getMemberId(),
			member.getEmail(),
			member.getNickname(),
			member.getProfileUrl()
		);
	}
}
