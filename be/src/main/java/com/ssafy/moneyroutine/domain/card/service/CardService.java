package com.ssafy.moneyroutine.domain.card.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.ssafy.moneyroutine.domain.card.dto.request.LinkCardRequestDto;
import com.ssafy.moneyroutine.domain.card.dto.response.AvailableCardDto;
import com.ssafy.moneyroutine.domain.card.dto.response.CardResponseDto;
import com.ssafy.moneyroutine.domain.card.entity.Card;
import com.ssafy.moneyroutine.domain.card.repository.CardRepository;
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
public class CardService {

    private final CardRepository cardRepository;
    private final MemberRepository memberRepository;
    private final SsafyApiClient ssafyApiClient;

    @Transactional(readOnly = true)
    public List<CardResponseDto> getCards(Long memberId) {
        return cardRepository.findAllByMemberId(memberId).stream()
                .map(CardResponseDto::from)
                .toList();
    }

    /**
     * SSAFY에 존재하지만 아직 우리 서비스에 연결하지 않은 카드 목록
     */
    @Transactional(readOnly = true)
    public List<AvailableCardDto> getAvailableCards(Long memberId) {
        Member member = getMemberWithUserKey(memberId);

        JsonNode response = ssafyApiClient.getCardList(member.getSsafyUserKey());
        JsonNode recNode = response.path("REC");

        if (recNode.isMissingNode() || !recNode.isArray()) {
            return List.of();
        }

        Set<String> linkedNos = cardRepository.findAllByMemberId(memberId).stream()
                .map(Card::getCardNo)
                .collect(Collectors.toSet());

        List<AvailableCardDto> result = new ArrayList<>();
        for (JsonNode node : recNode) {
            String cardNo = node.path("cardNo").asText();
            if (!linkedNos.contains(cardNo)) {
                result.add(AvailableCardDto.builder()
                        .cardNo(cardNo)
                        .cardName(node.path("cardName").asText())
                        .cardIssuerName(node.path("cardIssuerName").asText())
                        .cardExpiryDate(node.path("cardExpiryDate").asText())
                        .build());
            }
        }

        log.debug("연결 가능 카드 조회: memberId={}, count={}", memberId, result.size());
        return result;
    }

    /**
     * SSAFY에 이미 있는 카드를 우리 서비스에 연결 (새로 발급 X)
     */
    @Transactional
    public CardResponseDto linkCard(Long memberId, LinkCardRequestDto request) {
        Member member = getMemberWithUserKey(memberId);
        String cardNo = request.getCardNo();

        if (cardRepository.findByMemberIdAndCardNo(memberId, cardNo).isPresent()) {
            throw new BusinessException(ErrorCode.DATA_ALREADY_EXISTS);
        }

        // SSAFY에서 카드 상세 조회
        JsonNode response = ssafyApiClient.getCardList(member.getSsafyUserKey());
        JsonNode recNode = response.path("REC");

        JsonNode cardNode = null;
        for (JsonNode node : recNode) {
            if (cardNo.equals(node.path("cardNo").asText())) {
                cardNode = node;
                break;
            }
        }

        if (cardNode == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_RESOURCE);
        }

        Card card = cardRepository.save(Card.builder()
                .member(member)
                .cardNo(cardNo)
                .cvc(cardNode.path("cvc").asText())
                .cardName(cardNode.path("cardName").asText())
                .cardIssuer(cardNode.path("cardIssuerName").asText())
                .withdrawalAccountNo(cardNode.path("withdrawalAccountNo").asText())
                .cardExpiryDate(cardNode.path("cardExpiryDate").asText())
                .build());

        log.debug("카드 연결 완료: memberId={}, cardNo={}", memberId, cardNo);
        return CardResponseDto.from(card);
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
