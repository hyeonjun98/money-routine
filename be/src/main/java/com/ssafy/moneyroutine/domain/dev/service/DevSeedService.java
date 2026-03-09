package com.ssafy.moneyroutine.domain.dev.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.ssafy.moneyroutine.domain.account.entity.Account;
import com.ssafy.moneyroutine.domain.account.repository.AccountRepository;
import com.ssafy.moneyroutine.domain.card.entity.Card;
import com.ssafy.moneyroutine.domain.card.repository.CardRepository;
import com.ssafy.moneyroutine.domain.dev.dto.DevSeedResponseDto;
import com.ssafy.moneyroutine.domain.member.entity.Member;
import com.ssafy.moneyroutine.domain.member.repository.MemberRepository;
import com.ssafy.moneyroutine.domain.transaction.entity.SourceType;
import com.ssafy.moneyroutine.domain.transaction.entity.Transaction;
import com.ssafy.moneyroutine.domain.transaction.repository.TransactionRepository;
import com.ssafy.moneyroutine.global.error.ErrorCode;
import com.ssafy.moneyroutine.global.error.exception.BusinessException;
import com.ssafy.moneyroutine.global.ssafy.SsafyApiClient;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class DevSeedService {

    private final MemberRepository memberRepository;
    private final AccountRepository accountRepository;
    private final CardRepository cardRepository;
    private final TransactionRepository transactionRepository;
    private final SsafyApiClient ssafyApiClient;

    // 카테고리 ID 상수
    private static final String CAT_생활 = "CG-9ca85f66311a23d";
    private static final String CAT_교통 = "CG-4fa85f6455cad4a";
    private static final String CAT_대형마트 = "CG-4fa85f6425ad1d3";
    private static final String CAT_주유 = "CG-3fa85f6425e811e";
    private static final String CAT_통신 = "CG-7fa85f6425bc311";
    private static final String CAT_해외 = "CG-8fa85f6425e1123";
    private static final String CAT_교육 = "CG-6dd85f6425ez11o";

    @Transactional
    public DevSeedResponseDto seed(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_MEMBER));

        String userKey = member.getSsafyUserKey();
        if (userKey == null || userKey.isBlank()) {
            throw new BusinessException(ErrorCode.SSAFY_USER_KEY_NOT_FOUND);
        }

        log.debug("시딩 시작: memberId={}", memberId);

        // 1. 계좌 생성 (SSAFY API)
        String accountNo = createSsafyAccount(member, userKey);

        // 2. 카드 생성 (SSAFY API)
        String cardNo = createSsafyCard(member, userKey, accountNo);
        String cvc = cardRepository.findByMemberIdAndCardNo(memberId, cardNo)
                .map(Card::getCvc).orElse("000");

        // 3. 거래내역 직접 생성 (날짜 제어를 위해 DB 직접 삽입)
        List<Transaction> transactions = buildTransactions(member, accountNo, cardNo);
        transactionRepository.saveAll(transactions);

        log.debug("시딩 완료: memberId={}, 계좌={}, 카드={}, 거래{}건", memberId, accountNo, cardNo, transactions.size());

        return DevSeedResponseDto.builder()
                .accountNo(accountNo)
                .cardNo(cardNo)
                .transactionsCreated(transactions.size())
                .message("시딩 완료. 동기화 없이 대시보드에서 바로 확인 가능합니다.")
                .build();
    }

    private String createSsafyAccount(Member member, String userKey) {
        // 이미 계좌가 있으면 기존 계좌 사용
        JsonNode existingAccounts = ssafyApiClient.getAccountList(userKey);
        JsonNode existingRec = existingAccounts.path("REC");
        if (!existingRec.isMissingNode() && existingRec.isArray() && existingRec.size() > 0) {
            String accountNo = existingRec.get(0).path("accountNo").asText();
            log.debug("기존 계좌 사용: {}", accountNo);
            ensureAccountInDb(member, existingRec.get(0));
            return accountNo;
        }

        // 계좌 상품 조회 후 첫 번째 상품으로 개설
        JsonNode products = ssafyApiClient.getAccountProductList();
        JsonNode productsRec = products.path("REC");
        if (productsRec.isMissingNode() || !productsRec.isArray() || productsRec.isEmpty()) {
            throw new BusinessException(ErrorCode.SSAFY_API_ERROR);
        }
        String accountTypeUniqueNo = productsRec.get(0).path("accountTypeUniqueNo").asText();

        JsonNode created = ssafyApiClient.createAccount(userKey, accountTypeUniqueNo);
        String accountNo = created.path("REC").path("accountNo").asText();

        // 초기 잔액 입금
        ssafyApiClient.depositAccount(userKey, accountNo, 5_000_000L);

        // Account 엔티티 저장
        JsonNode recNode = productsRec.get(0);
        accountRepository.save(Account.builder()
                .member(member)
                .accountNo(accountNo)
                .bankCode(recNode.path("bankCode").asText())
                .bankName(recNode.path("bankName").asText())
                .accountName(recNode.path("accountName").asText())
                .accountBalance(5_000_000L)
                .build());

        log.debug("계좌 생성: {}", accountNo);
        return accountNo;
    }

    private void ensureAccountInDb(Member member, JsonNode accountNode) {
        String accountNo = accountNode.path("accountNo").asText();
        if (accountRepository.findByMemberIdAndAccountNo(member.getId(), accountNo).isEmpty()) {
            accountRepository.save(Account.builder()
                    .member(member)
                    .accountNo(accountNo)
                    .bankCode(accountNode.path("bankCode").asText())
                    .bankName(accountNode.path("bankName").asText())
                    .accountName(accountNode.path("accountName").asText())
                    .accountBalance(accountNode.path("accountBalance").asLong())
                    .build());
        }
    }

    private String createSsafyCard(Member member, String userKey, String accountNo) {
        // 이미 카드가 있으면 기존 카드 사용
        JsonNode existingCards = ssafyApiClient.getCardList(userKey);
        JsonNode existingRec = existingCards.path("REC");
        if (!existingRec.isMissingNode() && existingRec.isArray() && existingRec.size() > 0) {
            String cardNo = existingRec.get(0).path("cardNo").asText();
            log.debug("기존 카드 사용: {}", cardNo);
            ensureCardInDb(member, existingRec.get(0));
            return cardNo;
        }

        // 카드 상품 조회 후 첫 번째 상품으로 발급
        JsonNode products = ssafyApiClient.getCardProductList();
        JsonNode productsRec = products.path("REC");
        if (productsRec.isMissingNode() || !productsRec.isArray() || productsRec.isEmpty()) {
            throw new BusinessException(ErrorCode.SSAFY_API_ERROR);
        }
        String cardUniqueNo = productsRec.get(0).path("cardUniqueNo").asText();

        JsonNode created = ssafyApiClient.createCard(userKey, cardUniqueNo, accountNo);
        JsonNode rec = created.path("REC");
        String cardNo = rec.path("cardNo").asText();
        String cvc = rec.path("cvc").asText();

        // Card 엔티티 저장
        cardRepository.save(Card.builder()
                .member(member)
                .cardNo(cardNo)
                .cvc(cvc)
                .cardName(rec.path("cardName").asText())
                .cardIssuer(rec.path("cardIssuerName").asText())
                .withdrawalAccountNo(accountNo)
                .cardExpiryDate(rec.path("cardExpiryDate").asText())
                .build());

        log.debug("카드 생성: {}", cardNo);
        return cardNo;
    }

    private void ensureCardInDb(Member member, JsonNode cardNode) {
        String cardNo = cardNode.path("cardNo").asText();
        if (cardRepository.findByMemberIdAndCardNo(member.getId(), cardNo).isEmpty()) {
            cardRepository.save(Card.builder()
                    .member(member)
                    .cardNo(cardNo)
                    .cvc(cardNode.path("cvc").asText())
                    .cardName(cardNode.path("cardName").asText())
                    .cardIssuer(cardNode.path("cardIssuerName").asText())
                    .withdrawalAccountNo(cardNode.path("withdrawalAccountNo").asText())
                    .cardExpiryDate(cardNode.path("cardExpiryDate").asText())
                    .build());
        }
    }

    /**
     * 최근 3개월 거래내역 직접 생성 (날짜 제어를 위해 DB 직접 삽입)
     */
    private List<Transaction> buildTransactions(Member member, String accountNo, String cardNo) {
        List<Transaction> list = new ArrayList<>();
        LocalDate today = LocalDate.now();

        // --- 카드 거래 (카테고리별 분산) ---
        // 이번 달
        LocalDate thisMonth = today.withDayOfMonth(1);
        addCard(list, member, cardNo, thisMonth.plusDays(2), "스타벅스",       CAT_생활,   4500);
        addCard(list, member, cardNo, thisMonth.plusDays(3), "지하철",          CAT_교통,   1400);
        addCard(list, member, cardNo, thisMonth.plusDays(5), "이마트",          CAT_대형마트, 87000);
        addCard(list, member, cardNo, thisMonth.plusDays(7), "SK에너지",        CAT_주유,   65000);
        addCard(list, member, cardNo, thisMonth.plusDays(9), "SKT",            CAT_통신,  55000);
        addCard(list, member, cardNo, thisMonth.plusDays(10), "배달의민족",     CAT_생활,  23000);
        addCard(list, member, cardNo, thisMonth.plusDays(11), "버스",          CAT_교통,   1500);
        addCard(list, member, cardNo, thisMonth.plusDays(12), "아마존",        CAT_해외,  145000);
        addCard(list, member, cardNo, thisMonth.plusDays(13), "홈플러스",      CAT_대형마트, 53000);
        addCard(list, member, cardNo, thisMonth.plusDays(14), "올리브영",      CAT_생활,  34000);

        // 저번 달
        LocalDate lastMonth = today.minusMonths(1).withDayOfMonth(1);
        addCard(list, member, cardNo, lastMonth.plusDays(1), "스타벅스",       CAT_생활,   5000);
        addCard(list, member, cardNo, lastMonth.plusDays(4), "지하철",         CAT_교통,   1400);
        addCard(list, member, cardNo, lastMonth.plusDays(6), "코스트코",       CAT_대형마트, 123000);
        addCard(list, member, cardNo, lastMonth.plusDays(8), "GS칼텍스",      CAT_주유,   72000);
        addCard(list, member, cardNo, lastMonth.plusDays(10), "KT",           CAT_통신,  49000);
        addCard(list, member, cardNo, lastMonth.plusDays(12), "쿠팡이츠",     CAT_생활,  18500);
        addCard(list, member, cardNo, lastMonth.plusDays(15), "교보문고",     CAT_교육,  32000);
        addCard(list, member, cardNo, lastMonth.plusDays(17), "버스",         CAT_교통,   1500);
        addCard(list, member, cardNo, lastMonth.plusDays(20), "알리익스프레스", CAT_해외, 89000);
        addCard(list, member, cardNo, lastMonth.plusDays(22), "다이소",       CAT_생활,  12000);

        // 2달 전
        LocalDate twoMonthsAgo = today.minusMonths(2).withDayOfMonth(1);
        addCard(list, member, cardNo, twoMonthsAgo.plusDays(2), "투썸플레이스",  CAT_생활,  6500);
        addCard(list, member, cardNo, twoMonthsAgo.plusDays(5), "지하철",        CAT_교통,  1400);
        addCard(list, member, cardNo, twoMonthsAgo.plusDays(7), "이마트",        CAT_대형마트, 95000);
        addCard(list, member, cardNo, twoMonthsAgo.plusDays(9), "현대오일뱅크", CAT_주유,  58000);
        addCard(list, member, cardNo, twoMonthsAgo.plusDays(11), "LG유플러스",  CAT_통신,  52000);
        addCard(list, member, cardNo, twoMonthsAgo.plusDays(13), "요기요",      CAT_생활,  27000);
        addCard(list, member, cardNo, twoMonthsAgo.plusDays(16), "학원비",      CAT_교육,  280000);
        addCard(list, member, cardNo, twoMonthsAgo.plusDays(18), "버스",        CAT_교통,  1500);
        addCard(list, member, cardNo, twoMonthsAgo.plusDays(21), "해외직구",   CAT_해외,  210000);
        addCard(list, member, cardNo, twoMonthsAgo.plusDays(24), "편의점",     CAT_생활,  8900);

        // --- 계좌 출금 거래 ---
        addAccount(list, member, accountNo, thisMonth.plusDays(1),     "ATM출금",     50000);
        addAccount(list, member, accountNo, thisMonth.plusDays(6),     "공과금 납부", 90000);
        addAccount(list, member, accountNo, lastMonth.plusDays(3),     "ATM출금",     100000);
        addAccount(list, member, accountNo, lastMonth.plusDays(14),    "공과금 납부", 85000);
        addAccount(list, member, accountNo, twoMonthsAgo.plusDays(4), "ATM출금",     70000);
        addAccount(list, member, accountNo, twoMonthsAgo.plusDays(19), "관리비",     130000);

        return list;
    }

    private void addCard(List<Transaction> list, Member member, String cardNo,
                         LocalDate date, String merchantName, String categoryId, long amount) {
        list.add(Transaction.builder()
                .member(member)
                .transactionUniqueNo("seed-card-" + UUID.randomUUID())
                .sourceType(SourceType.CARD)
                .sourceId(cardNo)
                .transactionDate(date)
                .transactionTime(LocalTime.of(12, 0))
                .transactionType("결제")
                .amount(amount)
                .merchantName(merchantName)
                .categoryId(categoryId)
                .discountAmount(0L)
                .build());
    }

    private void addAccount(List<Transaction> list, Member member, String accountNo,
                            LocalDate date, String summary, long amount) {
        list.add(Transaction.builder()
                .member(member)
                .transactionUniqueNo("seed-acct-" + UUID.randomUUID())
                .sourceType(SourceType.ACCOUNT)
                .sourceId(accountNo)
                .transactionDate(date)
                .transactionTime(LocalTime.of(10, 0))
                .transactionType("출금")
                .amount(amount)
                .merchantName(summary)
                .categoryId(null)
                .discountAmount(0L)
                .build());
    }
}
