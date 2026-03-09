package com.ssafy.moneyroutine.domain.card.service;

import com.ssafy.moneyroutine.domain.card.dto.response.CardResponseDto;
import com.ssafy.moneyroutine.domain.card.repository.CardRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CardService {

    private final CardRepository cardRepository;

    @Transactional(readOnly = true)
    public List<CardResponseDto> getCards(Long memberId) {
        log.debug("카드 목록 조회: memberId={}", memberId);
        return cardRepository.findAllByMemberId(memberId).stream()
                .map(CardResponseDto::from)
                .toList();
    }
}
