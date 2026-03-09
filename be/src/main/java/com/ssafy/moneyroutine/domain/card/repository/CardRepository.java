package com.ssafy.moneyroutine.domain.card.repository;

import com.ssafy.moneyroutine.domain.card.entity.Card;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardRepository extends JpaRepository<Card, Long> {

    List<Card> findAllByMemberId(Long memberId);

    Optional<Card> findByMemberIdAndCardNo(Long memberId, String cardNo);

    boolean existsByMemberIdAndCardNo(Long memberId, String cardNo);
}
