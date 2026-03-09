package com.ssafy.moneyroutine.domain.account.repository;

import com.ssafy.moneyroutine.domain.account.entity.Account;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {

    List<Account> findAllByMemberId(Long memberId);

    Optional<Account> findByMemberIdAndAccountNo(Long memberId, String accountNo);

    boolean existsByMemberIdAndAccountNo(Long memberId, String accountNo);
}
