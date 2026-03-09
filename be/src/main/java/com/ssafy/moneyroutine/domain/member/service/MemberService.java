package com.ssafy.moneyroutine.domain.member.service;

import com.ssafy.moneyroutine.domain.member.dto.response.MemberInfoResponseDto;
import com.ssafy.moneyroutine.global.auth.request.SignupRequestDto;
import com.ssafy.moneyroutine.global.auth.response.EmailCheckResponseDto;
import com.ssafy.moneyroutine.global.auth.response.LoginResponseDto;
import com.ssafy.moneyroutine.global.auth.response.NicknameCheckResponseDto;

public interface MemberService {

	LoginResponseDto signup(SignupRequestDto request);

	EmailCheckResponseDto checkEmailExists(String email);

	NicknameCheckResponseDto checkNicknameExists(String nickname);

	void deleteMember(Long memberId);

	MemberInfoResponseDto getMyInfo(Long memberId);
}
