package com.ssafy.moneyroutine.domain.account.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.ssafy.moneyroutine.domain.account.dto.request.LinkAccountRequestDto;
import com.ssafy.moneyroutine.domain.account.dto.response.AccountResponseDto;
import com.ssafy.moneyroutine.domain.account.dto.response.AvailableAccountDto;
import com.ssafy.moneyroutine.domain.account.entity.Account;
import com.ssafy.moneyroutine.domain.account.repository.AccountRepository;
import com.ssafy.moneyroutine.domain.member.entity.Member;
import com.ssafy.moneyroutine.domain.member.repository.MemberRepository;
import com.ssafy.moneyroutine.global.error.ErrorCode;
import com.ssafy.moneyroutine.global.error.exception.BusinessException;
import com.ssafy.moneyroutine.global.ssafy.SsafyApiClient;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final MemberRepository memberRepository;
    private final SsafyApiClient ssafyApiClient;

    @Transactional(readOnly = true)
    public List<AccountResponseDto> getAccounts(Long memberId) {
        return accountRepository.findAllByMemberId(memberId).stream()
                .map(AccountResponseDto::from)
                .toList();
    }

    /**
     * SSAFY에 존재하지만 아직 우리 서비스에 연결하지 않은 계좌 목록
     */
    @Transactional(readOnly = true)
    public List<AvailableAccountDto> getAvailableAccounts(Long memberId) {
        Member member = getMemberWithUserKey(memberId);

        JsonNode response = ssafyApiClient.getAccountList(member.getSsafyUserKey());
        JsonNode recNode = response.path("REC");

        if (recNode.isMissingNode() || !recNode.isArray()) {
            return List.of();
        }

        Set<String> linkedNos = accountRepository.findAllByMemberId(memberId).stream()
                .map(Account::getAccountNo)
                .collect(Collectors.toSet());

        List<AvailableAccountDto> result = new ArrayList<>();
        for (JsonNode node : recNode) {
            String accountNo = node.path("accountNo").asText();
            if (!linkedNos.contains(accountNo)) {
                result.add(AvailableAccountDto.builder()
                        .accountNo(accountNo)
                        .bankCode(node.path("bankCode").asText())
                        .bankName(node.path("bankName").asText())
                        .accountName(node.path("accountName").asText())
                        .balance(node.path("accountBalance").asLong())
                        .build());
            }
        }

        log.debug("연결 가능 계좌 조회: memberId={}, count={}", memberId, result.size());
        return result;
    }

    /**
     * SSAFY에 이미 있는 계좌를 우리 서비스에 연결 (새로 개설 X)
     */
    @Transactional
    public AccountResponseDto linkAccount(Long memberId, LinkAccountRequestDto request) {
        Member member = getMemberWithUserKey(memberId);
        String accountNo = request.getAccountNo();

        if (accountRepository.existsByMemberIdAndAccountNo(memberId, accountNo)) {
            throw new BusinessException(ErrorCode.DATA_ALREADY_EXISTS);
        }

        // SSAFY에서 계좌 상세 조회
        JsonNode response = ssafyApiClient.getAccountList(member.getSsafyUserKey());
        JsonNode recNode = response.path("REC");

        JsonNode accountNode = null;
        for (JsonNode node : recNode) {
            if (accountNo.equals(node.path("accountNo").asText())) {
                accountNode = node;
                break;
            }
        }

        if (accountNode == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_RESOURCE);
        }

        Account account = accountRepository.save(Account.builder()
                .member(member)
                .accountNo(accountNo)
                .bankCode(accountNode.path("bankCode").asText())
                .bankName(accountNode.path("bankName").asText())
                .accountName(accountNode.path("accountName").asText())
                .accountBalance(accountNode.path("accountBalance").asLong())
                .build());

        log.debug("계좌 연결 완료: memberId={}, accountNo={}", memberId, accountNo);
        return AccountResponseDto.from(account);
    }

    private Member getMemberWithUserKey(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_MEMBER));
        if (member.getSsafyUserKey() == null || member.getSsafyUserKey().isBlank()) {
            throw new BusinessException(ErrorCode.SSAFY_USER_KEY_NOT_FOUND);
        }
        return member;
    }
}
