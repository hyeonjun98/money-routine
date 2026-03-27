package com.ssafy.moneyroutine.domain.dev.service;

import com.fasterxml.jackson.databind.JsonNode;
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
    private final TransactionRepository transactionRepository;
    private final SsafyApiClient ssafyApiClient;

    private static final String CAT_생활   = "CG-9ca85f66311a23d";
    private static final String CAT_교통   = "CG-4fa85f6455cad4a";
    private static final String CAT_대형마트 = "CG-4fa85f6425ad1d3";
    private static final String CAT_주유   = "CG-3fa85f6425e811e";
    private static final String CAT_통신   = "CG-7fa85f6425bc311";
    private static final String CAT_해외   = "CG-8fa85f6425e1123";
    private static final String CAT_교육   = "CG-6dd85f6425ez11o";

    @Transactional
    public DevSeedResponseDto seed(Long memberId, boolean reset) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_MEMBER));

        String userKey = member.getSsafyUserKey();
        if (userKey == null || userKey.isBlank()) {
            throw new BusinessException(ErrorCode.SSAFY_USER_KEY_NOT_FOUND);
        }

        log.debug("시딩 시작: memberId={}, reset={}", memberId, reset);

        if (reset) {
            int deleted = transactionRepository.deleteAllSeedTransactionsByMemberId(memberId);
            log.debug("기존 seed 데이터 삭제: {}건", deleted);
        }

        String accountNo = ensureSsafyAccount(userKey);
        String cardNo    = ensureSsafyCard(userKey, accountNo);

        List<Transaction> transactions = buildTransactions(member, accountNo, cardNo);
        transactionRepository.saveAll(transactions);

        log.debug("시딩 완료: memberId={}, 계좌={}, 카드={}, 거래{}건", memberId, accountNo, cardNo, transactions.size());

        return DevSeedResponseDto.builder()
                .accountNo(accountNo)
                .cardNo(cardNo)
                .transactionsCreated(transactions.size())
                .message("시딩 완료. 마이페이지에서 계좌/카드를 연결하면 대시보드에서 바로 확인 가능합니다.")
                .build();
    }

    private String ensureSsafyAccount(String userKey) {
        JsonNode existing = ssafyApiClient.getAccountList(userKey);
        JsonNode existingRec = existing.path("REC");
        if (!existingRec.isMissingNode() && existingRec.isArray() && existingRec.size() > 0) {
            String accountNo = existingRec.get(0).path("accountNo").asText();
            log.debug("기존 SSAFY 계좌 사용: {}", accountNo);
            return accountNo;
        }

        JsonNode products = ssafyApiClient.getAccountProductList();
        JsonNode productsRec = products.path("REC");
        if (productsRec.isMissingNode() || !productsRec.isArray() || productsRec.isEmpty()) {
            throw new BusinessException(ErrorCode.SSAFY_API_ERROR);
        }

        String accountTypeUniqueNo = productsRec.get(0).path("accountTypeUniqueNo").asText();
        JsonNode created = ssafyApiClient.createAccount(userKey, accountTypeUniqueNo);
        String accountNo = created.path("REC").path("accountNo").asText();

        ssafyApiClient.depositAccount(userKey, accountNo, 5_000_000L);
        log.debug("SSAFY 계좌 생성: {}", accountNo);
        return accountNo;
    }

    private String ensureSsafyCard(String userKey, String accountNo) {
        JsonNode existing = ssafyApiClient.getCardList(userKey);
        JsonNode existingRec = existing.path("REC");
        if (!existingRec.isMissingNode() && existingRec.isArray() && existingRec.size() > 0) {
            String cardNo = existingRec.get(0).path("cardNo").asText();
            log.debug("기존 SSAFY 카드 사용: {}", cardNo);
            return cardNo;
        }

        JsonNode products = ssafyApiClient.getCardProductList();
        JsonNode productsRec = products.path("REC");
        if (productsRec.isMissingNode() || !productsRec.isArray() || productsRec.isEmpty()) {
            throw new BusinessException(ErrorCode.SSAFY_API_ERROR);
        }

        String cardUniqueNo = productsRec.get(0).path("cardUniqueNo").asText();
        JsonNode created = ssafyApiClient.createCard(userKey, cardUniqueNo, accountNo);
        String cardNo = created.path("REC").path("cardNo").asText();
        log.debug("SSAFY 카드 생성: {}", cardNo);
        return cardNo;
    }

    /**
     * 6개월치 거래내역 생성.
     * - 시간대: 아침/오전/점심/오후/저녁/심야 골고루 분산
     * - 월별 지출 규모: 자연스러운 증감 패턴 (약 35만 → 50만 → 65만 → 80만 → 95만 → 55만)
     */
    private List<Transaction> buildTransactions(Member member, String accountNo, String cardNo) {
        List<Transaction> list = new ArrayList<>();
        LocalDate today = LocalDate.now();

        // ── 5개월 전 (~350,000원) ────────────────────────────────────────────
        LocalDate m5 = today.minusMonths(5).withDayOfMonth(1);
        c(list, member, cardNo, m5.plusDays(1),  t(7,45),  "지하철",       CAT_교통,     1400);
        c(list, member, cardNo, m5.plusDays(2),  t(9,10),  "스타벅스",     CAT_생활,     5500);
        c(list, member, cardNo, m5.plusDays(4),  t(12,30), "배달의민족",   CAT_생활,    22000);
        c(list, member, cardNo, m5.plusDays(6),  t(19,00), "이마트",       CAT_대형마트, 87000);
        c(list, member, cardNo, m5.plusDays(9),  t(8,00),  "버스",         CAT_교통,     1500);
        c(list, member, cardNo, m5.plusDays(11), t(14,20), "올리브영",     CAT_생활,    28000);
        c(list, member, cardNo, m5.plusDays(14), t(21,30), "쿠팡이츠",     CAT_생활,    19500);
        c(list, member, cardNo, m5.plusDays(16), t(11,00), "SK에너지",     CAT_주유,    62000);
        c(list, member, cardNo, m5.plusDays(19), t(17,30), "편의점 CU",    CAT_생활,     8200);
        c(list, member, cardNo, m5.plusDays(22), t(10,30), "KT",           CAT_통신,    49000);
        c(list, member, cardNo, m5.plusDays(24), t(20,00), "넷플릭스",     CAT_생활,    17000);
        a(list, member, accountNo, m5.plusDays(3),  t(10,00), "ATM출금",    50000);
        a(list, member, accountNo, m5.plusDays(15), t(11,30), "공과금 납부",75000);

        // ── 4개월 전 (~500,000원) ────────────────────────────────────────────
        LocalDate m4 = today.minusMonths(4).withDayOfMonth(1);
        c(list, member, cardNo, m4.plusDays(1),  t(7,50),  "지하철",       CAT_교통,     1400);
        c(list, member, cardNo, m4.plusDays(3),  t(13,00), "롯데리아",     CAT_생활,    12000);
        c(list, member, cardNo, m4.plusDays(5),  t(20,15), "배달의민족",   CAT_생활,    27500);
        c(list, member, cardNo, m4.plusDays(7),  t(11,30), "코스트코",     CAT_대형마트,138000);
        c(list, member, cardNo, m4.plusDays(10), t(8,30),  "버스",         CAT_교통,     1500);
        c(list, member, cardNo, m4.plusDays(12), t(15,00), "다이소",       CAT_생활,    13500);
        c(list, member, cardNo, m4.plusDays(14), t(22,00), "편의점 GS25",  CAT_생활,     7200);
        c(list, member, cardNo, m4.plusDays(16), t(10,00), "현대오일뱅크", CAT_주유,    58000);
        c(list, member, cardNo, m4.plusDays(18), t(9,30),  "교보문고",     CAT_교육,    24000);
        c(list, member, cardNo, m4.plusDays(20), t(17,00), "LG유플러스",   CAT_통신,    52000);
        c(list, member, cardNo, m4.plusDays(23), t(19,30), "알리익스프레스", CAT_해외,  75000);
        c(list, member, cardNo, m4.plusDays(26), t(16,45), "홈플러스",     CAT_대형마트, 62000);
        a(list, member, accountNo, m4.plusDays(2),  t(10,00), "ATM출금",    80000);
        a(list, member, accountNo, m4.plusDays(17), t(9,00),  "관리비",     85000);

        // ── 3개월 전 (~650,000원) ────────────────────────────────────────────
        LocalDate m3 = today.minusMonths(3).withDayOfMonth(1);
        c(list, member, cardNo, m3.plusDays(1),  t(7,40),  "지하철",       CAT_교통,     1400);
        c(list, member, cardNo, m3.plusDays(2),  t(9,00),  "스타벅스",     CAT_생활,     6000);
        c(list, member, cardNo, m3.plusDays(4),  t(12,00), "배달의민족",   CAT_생활,    32000);
        c(list, member, cardNo, m3.plusDays(6),  t(18,30), "이마트",       CAT_대형마트,112000);
        c(list, member, cardNo, m3.plusDays(8),  t(8,10),  "버스",         CAT_교통,     1500);
        c(list, member, cardNo, m3.plusDays(10), t(13,30), "투썸플레이스", CAT_생활,     8500);
        c(list, member, cardNo, m3.plusDays(12), t(21,00), "쿠팡이츠",     CAT_생활,    24500);
        c(list, member, cardNo, m3.plusDays(14), t(10,30), "GS칼텍스",     CAT_주유,    72000);
        c(list, member, cardNo, m3.plusDays(17), t(8,00),  "지하철",       CAT_교통,     1400);
        c(list, member, cardNo, m3.plusDays(19), t(17,00), "SKT",          CAT_통신,    55000);
        c(list, member, cardNo, m3.plusDays(21), t(20,00), "해외직구",     CAT_해외,    95000);
        c(list, member, cardNo, m3.plusDays(23), t(15,30), "올리브영",     CAT_생활,    34000);
        c(list, member, cardNo, m3.plusDays(26), t(19,15), "편의점 세븐일레븐", CAT_생활, 9800);
        a(list, member, accountNo, m3.plusDays(3),  t(10,00), "ATM출금",    100000);
        a(list, member, accountNo, m3.plusDays(16), t(11,00), "공과금 납부", 80000);

        // ── 2개월 전 (~800,000원) ────────────────────────────────────────────
        LocalDate m2 = today.minusMonths(2).withDayOfMonth(1);
        c(list, member, cardNo, m2.plusDays(1),  t(7,45),  "지하철",       CAT_교통,     1400);
        c(list, member, cardNo, m2.plusDays(2),  t(9,20),  "투썸플레이스", CAT_생활,     6500);
        c(list, member, cardNo, m2.plusDays(4),  t(12,30), "요기요",       CAT_생활,    27000);
        c(list, member, cardNo, m2.plusDays(6),  t(19,00), "이마트",       CAT_대형마트, 95000);
        c(list, member, cardNo, m2.plusDays(8),  t(8,00),  "버스",         CAT_교통,     1500);
        c(list, member, cardNo, m2.plusDays(10), t(14,00), "올리브영",     CAT_생활,    38000);
        c(list, member, cardNo, m2.plusDays(12), t(21,30), "편의점 CU",    CAT_생활,     8900);
        c(list, member, cardNo, m2.plusDays(14), t(10,30), "학원비",       CAT_교육,   280000);
        c(list, member, cardNo, m2.plusDays(16), t(8,15),  "지하철",       CAT_교통,     1400);
        c(list, member, cardNo, m2.plusDays(18), t(13,00), "아마존",       CAT_해외,   145000);
        c(list, member, cardNo, m2.plusDays(20), t(16,30), "LG유플러스",   CAT_통신,    52000);
        c(list, member, cardNo, m2.plusDays(22), t(18,00), "편의점 GS25",  CAT_생활,     6500);
        c(list, member, cardNo, m2.plusDays(25), t(20,45), "쿠팡이츠",     CAT_생활,    21000);
        a(list, member, accountNo, m2.plusDays(3),  t(10,00), "ATM출금",    100000);
        a(list, member, accountNo, m2.plusDays(19), t(11,00), "관리비",     130000);

        // ── 1개월 전 (~950,000원) ────────────────────────────────────────────
        LocalDate m1 = today.minusMonths(1).withDayOfMonth(1);
        c(list, member, cardNo, m1.plusDays(1),  t(7,50),  "지하철",       CAT_교통,     1400);
        c(list, member, cardNo, m1.plusDays(2),  t(8,45),  "스타벅스",     CAT_생활,     5000);
        c(list, member, cardNo, m1.plusDays(3),  t(11,30), "코스트코",     CAT_대형마트,123000);
        c(list, member, cardNo, m1.plusDays(5),  t(13,00), "배달의민족",   CAT_생활,    34000);
        c(list, member, cardNo, m1.plusDays(7),  t(18,30), "GS칼텍스",    CAT_주유,    72000);
        c(list, member, cardNo, m1.plusDays(9),  t(8,00),  "버스",         CAT_교통,     1500);
        c(list, member, cardNo, m1.plusDays(11), t(20,30), "쿠팡이츠",     CAT_생활,    28500);
        c(list, member, cardNo, m1.plusDays(13), t(10,00), "KT",           CAT_통신,    49000);
        c(list, member, cardNo, m1.plusDays(14), t(15,00), "교보문고",     CAT_교육,    32000);
        c(list, member, cardNo, m1.plusDays(16), t(7,40),  "지하철",       CAT_교통,     1400);
        c(list, member, cardNo, m1.plusDays(18), t(22,00), "편의점 세븐일레븐", CAT_생활, 11200);
        c(list, member, cardNo, m1.plusDays(20), t(14,30), "알리익스프레스", CAT_해외,   89000);
        c(list, member, cardNo, m1.plusDays(22), t(19,00), "홈플러스",     CAT_대형마트, 67000);
        c(list, member, cardNo, m1.plusDays(24), t(9,15),  "올리브영",     CAT_생활,    42000);
        c(list, member, cardNo, m1.plusDays(26), t(17,45), "다이소",       CAT_생활,    16500);
        c(list, member, cardNo, m1.plusDays(28), t(21,15), "배달의민족",   CAT_생활,    29000);
        a(list, member, accountNo, m1.plusDays(3),  t(10,00), "ATM출금",    100000);
        a(list, member, accountNo, m1.plusDays(14), t(11,00), "공과금 납부", 85000);
        a(list, member, accountNo, m1.plusDays(27), t(10,30), "관리비",     130000);

        // ── 이번 달 (월 중반까지, ~550,000원) ────────────────────────────────
        LocalDate m0 = today.withDayOfMonth(1);
        c(list, member, cardNo, m0.plusDays(1),  t(7,45),  "지하철",       CAT_교통,     1400);
        c(list, member, cardNo, m0.plusDays(2),  t(9,10),  "스타벅스",     CAT_생활,     5500);
        c(list, member, cardNo, m0.plusDays(3),  t(12,00), "쿠팡이츠",     CAT_생활,    31000);
        c(list, member, cardNo, m0.plusDays(4),  t(19,30), "이마트",       CAT_대형마트, 92000);
        c(list, member, cardNo, m0.plusDays(5),  t(8,20),  "버스",         CAT_교통,     1500);
        c(list, member, cardNo, m0.plusDays(6),  t(11,00), "SK에너지",     CAT_주유,    65000);
        c(list, member, cardNo, m0.plusDays(7),  t(13,30), "배달의민족",   CAT_생활,    23000);
        c(list, member, cardNo, m0.plusDays(8),  t(22,30), "편의점 CU",    CAT_생활,     9300);
        c(list, member, cardNo, m0.plusDays(9),  t(17,00), "SKT",          CAT_통신,    55000);
        c(list, member, cardNo, m0.plusDays(10), t(14,00), "올리브영",     CAT_생활,    36000);
        c(list, member, cardNo, m0.plusDays(11), t(20,00), "요기요",       CAT_생활,    18500);
        c(list, member, cardNo, m0.plusDays(12), t(15,30), "아마존",       CAT_해외,   145000);
        c(list, member, cardNo, m0.plusDays(13), t(10,30), "홈플러스",     CAT_대형마트, 53000);
        c(list, member, cardNo, m0.plusDays(14), t(8,00),  "지하철",       CAT_교통,     1400);
        a(list, member, accountNo, m0.plusDays(1),  t(10,00), "ATM출금",    50000);
        a(list, member, accountNo, m0.plusDays(6),  t(11,30), "공과금 납부", 90000);

        return list;
    }

    private static LocalTime t(int hour, int minute) {
        return LocalTime.of(hour, minute);
    }

    private void c(List<Transaction> list, Member member, String cardNo,
                   LocalDate date, LocalTime time, String merchantName, String categoryId, long amount) {
        list.add(Transaction.builder()
                .member(member)
                .transactionUniqueNo("seed-card-" + UUID.randomUUID())
                .sourceType(SourceType.CARD)
                .sourceId(cardNo)
                .transactionDate(date)
                .transactionTime(time)
                .transactionType("결제")
                .amount(amount)
                .merchantName(merchantName)
                .categoryId(categoryId)
                .discountAmount(0L)
                .build());
    }

    private void a(List<Transaction> list, Member member, String accountNo,
                   LocalDate date, LocalTime time, String summary, long amount) {
        list.add(Transaction.builder()
                .member(member)
                .transactionUniqueNo("seed-acct-" + UUID.randomUUID())
                .sourceType(SourceType.ACCOUNT)
                .sourceId(accountNo)
                .transactionDate(date)
                .transactionTime(time)
                .transactionType("출금")
                .amount(amount)
                .merchantName(summary)
                .categoryId(null)
                .discountAmount(0L)
                .build());
    }
}
