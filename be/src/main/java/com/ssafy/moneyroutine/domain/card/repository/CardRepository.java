package com.ssafy.moneyroutine.domain.card.repository;

import com.ssafy.moneyroutine.domain.card.entity.Card;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardRepository extends JpaRepository<Card, Long> {

    List<Card> findAllByMemberId(Long memberId);

    boolean existsByMemberIdAndCardNo(Long memberId, String cardNo);
}
