package com.ssafy.moneyroutine.domain.sync.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.ssafy.moneyroutine.domain.account.entity.Account;
import com.ssafy.moneyroutine.domain.account.repository.AccountRepository;
import com.ssafy.moneyroutine.domain.card.entity.Card;
import com.ssafy.moneyroutine.domain.card.repository.CardRepository;
import com.ssafy.moneyroutine.domain.member.entity.Member;
import com.ssafy.moneyroutine.domain.member.repository.MemberRepository;
import com.ssafy.moneyroutine.domain.sync.dto.request.SyncRequestDto;
import com.ssafy.moneyroutine.domain.sync.dto.response.SyncResponseDto;
import com.ssafy.moneyroutine.domain.transaction.entity.SourceType;
import com.ssafy.moneyroutine.domain.transaction.entity.Transaction;
import com.ssafy.moneyroutine.domain.transaction.repository.TransactionRepository;
import com.ssafy.moneyroutine.global.error.ErrorCode;
import com.ssafy.moneyroutine.global.error.exception.BusinessException;
import com.ssafy.moneyroutine.global.ssafy.SsafyApiClient;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SyncService {

    private final SsafyApiClient ssafyApiClient;
    private final MemberRepository memberRepository;
    private final AccountRepository accountRepository;
    private final CardRepository cardRepository;
    private final TransactionRepository transactionRepository;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HHmmss");

    @Transactional
    public SyncResponseDto syncAll(Long memberId, SyncRequestDto request) {
        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new BusinessException(ErrorCode.SYNC_INVALID_DATE_RANGE);
        }

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_MEMBER));

        String userKey = member.getSsafyUserKey();
        if (userKey == null || userKey.isBlank()) {
            throw new BusinessException(ErrorCode.SSAFY_USER_KEY_NOT_FOUND);
        }

        String startDate = request.getStartDate().format(DATE_FMT);
        String endDate = request.getEndDate().format(DATE_FMT);

        log.debug("동기화 시작: memberId={}, {}~{}", memberId, startDate, endDate);

        int totalSynced = 0;
        int newCount = 0;

        // 1. 계좌 동기화 + 계좌 거래내역 동기화
        int[] accountResult = syncAccounts(member, userKey, startDate, endDate);
        totalSynced += accountResult[0];
        newCount += accountResult[1];

        // 2. 카드 동기화 + 카드 거래내역 동기화
        int[] cardResult = syncCards(member, userKey, startDate, endDate);
        totalSynced += cardResult[0];
        newCount += cardResult[1];

        log.debug("동기화 완료: memberId={}, 총 {}건 조회, {}건 신규 저장", memberId, totalSynced, newCount);

        return SyncResponseDto.builder()
                .syncedTransactions(totalSynced)
                .newTransactions(newCount)
                .syncedAt(LocalDateTime.now())
                .build();
    }

    private int[] syncAccounts(Member member, String userKey, String startDate, String endDate) {
        JsonNode accountListResponse = ssafyApiClient.getAccountList(userKey);
        JsonNode recNode = accountListResponse.path("REC");

        if (recNode.isMissingNode() || !recNode.isArray()) {
            log.debug("계좌 없음: memberId={}", member.getId());
            return new int[]{0, 0};
        }

        int totalSynced = 0;
        int newCount = 0;

        for (JsonNode accountNode : recNode) {
            String accountNo = accountNode.path("accountNo").asText();
            String bankCode = accountNode.path("bankCode").asText();
            String bankName = accountNode.path("bankName").asText();
            String accountName = accountNode.path("accountName").asText();
            long balance = accountNode.path("accountBalance").asLong();

            // 계좌 저장 또는 업데이트
            Account account = accountRepository.findByMemberIdAndAccountNo(member.getId(), accountNo)
                    .orElseGet(() -> accountRepository.save(Account.builder()
                            .member(member)
                            .accountNo(accountNo)
                            .bankCode(bankCode)
                            .bankName(bankName)
                            .accountName(accountName)
                            .accountBalance(balance)
                            .build()));

            account.syncBalance(balance);

            // 계좌 거래내역 동기화
            int[] txResult = syncAccountTransactions(member, userKey, accountNo, startDate, endDate);
            totalSynced += txResult[0];
            newCount += txResult[1];
        }

        return new int[]{totalSynced, newCount};
    }

    private int[] syncAccountTransactions(Member member, String userKey,
                                          String accountNo, String startDate, String endDate) {
        JsonNode response = ssafyApiClient.getAccountTransactions(userKey, accountNo, startDate, endDate);
        JsonNode recNode = response.path("REC");

        if (recNode.isMissingNode()) {
            return new int[]{0, 0};
        }

        JsonNode listNode = recNode.path("list");
        if (listNode.isMissingNode() || !listNode.isArray()) {
            return new int[]{0, 0};
        }

        int totalSynced = 0;
        int newCount = 0;
        List<Transaction> newTransactions = new ArrayList<>();

        for (JsonNode txNode : listNode) {
            totalSynced++;
            String uniqueNo = txNode.path("transactionUniqueNo").asText();

            if (transactionRepository.existsByMemberIdAndTransactionUniqueNo(member.getId(), uniqueNo)) {
                continue;
            }

            String txDate = txNode.path("transactionDate").asText();
            String txTime = txNode.path("transactionTime").asText();
            String txType = txNode.path("transactionTypeName").asText();
            long amount = txNode.path("transactionBalance").asLong();
            String summary = txNode.path("transactionSummary").asText();

            Transaction transaction = Transaction.builder()
                    .member(member)
                    .transactionUniqueNo(uniqueNo)
                    .sourceType(SourceType.ACCOUNT)
                    .sourceId(accountNo)
                    .transactionDate(LocalDate.parse(txDate, DATE_FMT))
                    .transactionTime(LocalTime.parse(txTime, TIME_FMT))
                    .transactionType(txType)
                    .amount(amount)
                    .merchantName(summary)
                    .build();

            newTransactions.add(transaction);
            newCount++;
        }

        if (!newTransactions.isEmpty()) {
            transactionRepository.saveAll(newTransactions);
        }

        return new int[]{totalSynced, newCount};
    }

    private int[] syncCards(Member member, String userKey, String startDate, String endDate) {
        JsonNode cardListResponse = ssafyApiClient.getCardList(userKey);
        JsonNode recNode = cardListResponse.path("REC");

        if (recNode.isMissingNode() || !recNode.isArray()) {
            log.debug("카드 없음: memberId={}", member.getId());
            return new int[]{0, 0};
        }

        int totalSynced = 0;
        int newCount = 0;

        for (JsonNode cardNode : recNode) {
            String cardNo = cardNode.path("cardNo").asText();
            String cvc = cardNode.path("cvc").asText();
            String cardName = cardNode.path("cardName").asText();
            String cardIssuerName = cardNode.path("cardIssuerName").asText();
            String withdrawalAccountNo = cardNode.path("withdrawalAccountNo").asText();
            String cardExpiryDate = cardNode.path("cardExpiryDate").asText();

            // 카드 저장 또는 업데이트
            Card card = cardRepository.findByMemberIdAndCardNo(member.getId(), cardNo)
                    .orElseGet(() -> cardRepository.save(Card.builder()
                            .member(member)
                            .cardNo(cardNo)
                            .cvc(cvc)
                            .cardName(cardName)
                            .cardIssuer(cardIssuerName)
                            .withdrawalAccountNo(withdrawalAccountNo)
                            .cardExpiryDate(cardExpiryDate)
                            .build()));

            card.updateSyncedAt();

            // 카드 거래내역 동기화
            int[] txResult = syncCardTransactions(member, userKey, cardNo, cvc, startDate, endDate);
            totalSynced += txResult[0];
            newCount += txResult[1];
        }

        return new int[]{totalSynced, newCount};
    }

    private int[] syncCardTransactions(Member member, String userKey,
                                       String cardNo, String cvc,
                                       String startDate, String endDate) {
        JsonNode response = ssafyApiClient.getCardTransactions(userKey, cardNo, cvc, startDate, endDate);
        JsonNode recNode = response.path("REC");

        if (recNode.isMissingNode()) {
            return new int[]{0, 0};
        }

        JsonNode txListNode = recNode.path("transactionList");
        if (txListNode.isMissingNode() || !txListNode.isArray()) {
            return new int[]{0, 0};
        }

        int totalSynced = 0;
        int newCount = 0;
        List<Transaction> newTransactions = new ArrayList<>();

        for (JsonNode txNode : txListNode) {
            totalSynced++;
            String uniqueNo = txNode.path("transactionUniqueNo").asText();

            if (transactionRepository.existsByMemberIdAndTransactionUniqueNo(member.getId(), uniqueNo)) {
                continue;
            }

            String txDate = txNode.path("transactionDate").asText();
            String txTime = txNode.path("transactionTime").asText();
            long amount = txNode.path("transactionBalance").asLong();
            String merchantName = txNode.path("merchantName").asText();
            String categoryId = txNode.path("categoryId").asText();

            Transaction transaction = Transaction.builder()
                    .member(member)
                    .transactionUniqueNo(uniqueNo)
                    .sourceType(SourceType.CARD)
                    .sourceId(cardNo)
                    .transactionDate(LocalDate.parse(txDate, DATE_FMT))
                    .transactionTime(LocalTime.parse(txTime, TIME_FMT))
                    .transactionType("결제")
                    .amount(amount)
                    .merchantName(merchantName)
                    .categoryId(categoryId)
                    .build();

            newTransactions.add(transaction);
            newCount++;
        }

        if (!newTransactions.isEmpty()) {
            transactionRepository.saveAll(newTransactions);
        }

        return new int[]{totalSynced, newCount};
    }
}
