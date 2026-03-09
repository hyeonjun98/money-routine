package com.ssafy.moneyroutine.domain.member.service;

import com.ssafy.moneyroutine.domain.member.dto.response.MemberInfoResponseDto;
import com.ssafy.moneyroutine.domain.member.entity.Member;
import com.ssafy.moneyroutine.domain.member.mapper.MemberMapper;
import com.ssafy.moneyroutine.domain.member.repository.MemberRepository;
import com.ssafy.moneyroutine.global.auth.UserDetailsImpl;
import com.ssafy.moneyroutine.global.auth.jwt.JwtUtil;
import com.ssafy.moneyroutine.global.auth.request.SignupRequestDto;
import com.ssafy.moneyroutine.global.auth.response.EmailCheckResponseDto;
import com.ssafy.moneyroutine.global.auth.response.LoginResponseDto;
import com.ssafy.moneyroutine.global.auth.response.NicknameCheckResponseDto;
import com.ssafy.moneyroutine.global.auth.service.RefreshTokenService;
import com.ssafy.moneyroutine.global.error.ErrorCode;
import com.ssafy.moneyroutine.global.error.exception.BusinessException;
import com.ssafy.moneyroutine.global.ssafy.SsafyApiClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberServiceImpl implements MemberService {

	private final MemberRepository memberRepository;
	private final MemberMapper memberMapper;
	private final PasswordEncoder passwordEncoder;
	private final RefreshTokenService refreshTokenService;
	private final SsafyApiClient ssafyApiClient;
	private final JwtUtil jwtUtil;

	@Override
	@Transactional
	public LoginResponseDto signup(SignupRequestDto signupDto) {
		// 1. 이메일, 닉네임 중복 검증
		if (memberRepository.existsByEmail(signupDto.email())) {
			throw new BusinessException(ErrorCode.DUPLICATED_USER);
		}

		if (memberRepository.existsByNickname(signupDto.nickname())) {
			throw new BusinessException(ErrorCode.DUPLICATED_USER_NICKNAME);
		}

		// 2. SSAFY 금융망에 사용자 등록 → userKey 발급
		String ssafyUserKey = ssafyApiClient.createSsafyMember(signupDto.email());
		log.debug("SSAFY 금융망 사용자 등록 완료: email={}", signupDto.email());

		// 3. Member 생성 및 저장
		Member member = Member.builder()
			.email(signupDto.email())
			.password(passwordEncoder.encode(signupDto.password()))
			.nickname(signupDto.nickname())
			.build();
		member.updateSsafyUserKey(ssafyUserKey);
		Member saved = memberRepository.save(member);

		// 4. 회원가입 완료 즉시 토큰 발급 (자동 로그인)
		UserDetailsImpl userDetails = new UserDetailsImpl(saved);
		String accessToken = jwtUtil.generateAccessToken(userDetails);
		String refreshToken = jwtUtil.generateRefreshToken(userDetails);
		refreshTokenService.saveRefreshToken(saved.getEmail(), refreshToken);

		log.debug("회원가입 완료 및 자동 로그인 처리: email={}", saved.getEmail());
		return new LoginResponseDto(accessToken, saved.getId(), saved.getEmail(), saved.getNickname());
	}

	@Override
	public EmailCheckResponseDto checkEmailExists(String email) {
		boolean exists = memberRepository.existsByEmail(email);
		return new EmailCheckResponseDto(exists);
	}

	@Override
	public NicknameCheckResponseDto checkNicknameExists(String nickname) {
		boolean exists = memberRepository.existsByNickname(nickname);
		return new NicknameCheckResponseDto(exists);
	}

	@Override
	@Transactional
	public void deleteMember(Long memberId) {
		Member member = memberRepository.findById(memberId)
			.orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_MEMBER));

		// Redis에서 RefreshToken 삭제
		refreshTokenService.deleteRefreshToken(member.getEmail());

		memberRepository.delete(member);
	}

	@Override
	public MemberInfoResponseDto getMyInfo(Long memberId) {
		Member member = memberRepository.findById(memberId)
			.orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_MEMBER));
		return new MemberInfoResponseDto(
			member.getId(),
			member.getEmail(),
			member.getProfileUrl(),
			member.getNickname()
		);
	}
}
