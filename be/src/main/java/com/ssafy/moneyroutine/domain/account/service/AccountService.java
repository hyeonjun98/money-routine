package com.ssafy.moneyroutine.domain.account.service;

import com.ssafy.moneyroutine.domain.account.dto.response.AccountResponseDto;
import com.ssafy.moneyroutine.domain.account.repository.AccountRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;

    @Transactional(readOnly = true)
    public List<AccountResponseDto> getAccounts(Long memberId) {
        log.debug("계좌 목록 조회: memberId={}", memberId);
        return accountRepository.findAllByMemberId(memberId).stream()
                .map(AccountResponseDto::from)
                .toList();
    }
}
