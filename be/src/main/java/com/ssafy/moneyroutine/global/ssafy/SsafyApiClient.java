package com.ssafy.moneyroutine.global.ssafy;

import com.fasterxml.jackson.databind.JsonNode;
import com.ssafy.moneyroutine.global.error.ErrorCode;
import com.ssafy.moneyroutine.global.error.exception.BusinessException;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Slf4j
@Component
@RequiredArgsConstructor
public class SsafyApiClient {

    @Qualifier("ssafyRestClient")
    private final RestClient ssafyRestClient;

    private final SsafyHeaderBuilder headerBuilder;
    private final SsafyApiProperties properties;

    /**
     * 2.2.1 SSAFY 사용자 계정 생성 - 회원가입 시 호출하여 userKey 발급
     */
    public String createSsafyMember(String email) {
        log.debug("SSAFY 사용자 계정 생성 요청: email={}", email);

        Map<String, String> body = new HashMap<>();
        body.put("apiKey", properties.getKey());
        body.put("userId", email);

        try {
            JsonNode response = ssafyRestClient.post()
                    .uri("/member")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(JsonNode.class);

            String userKey = response.path("userKey").asText();
            log.debug("SSAFY 사용자 계정 생성 완료: email={}, userKey={}", email, userKey);
            return userKey;

        } catch (HttpClientErrorException e) {
            log.warn("SSAFY 사용자 계정 생성 실패 (클라이언트 오류): email={}, status={}", email, e.getStatusCode());
            throw new BusinessException(ErrorCode.SSAFY_INVALID_USER_ID);
        } catch (RestClientException e) {
            log.error("SSAFY 사용자 계정 생성 실패: email={}", email, e);
            throw new BusinessException(ErrorCode.EXTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 2.2.2 SSAFY 사용자 계정 조회 - 로그인 시 기존 userKey 조회
     */
    public String searchSsafyMember(String email) {
        log.debug("SSAFY 사용자 계정 조회 요청: email={}", email);

        Map<String, String> body = new HashMap<>();
        body.put("apiKey", properties.getKey());
        body.put("userId", email);

        try {
            JsonNode response = ssafyRestClient.post()
                    .uri("/member/search")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(JsonNode.class);

            return response.path("userKey").asText();

        } catch (RestClientException e) {
            log.error("SSAFY 사용자 계정 조회 실패: email={}", email, e);
            throw new BusinessException(ErrorCode.EXTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 2.4.4 계좌 목록 조회
     */
    public JsonNode getAccountList(String userKey) {
        log.debug("SSAFY 계좌 목록 조회: userKey={}", userKey);

        Map<String, Object> body = Map.of(
            "Header", headerBuilder.build("inquireDemandDepositAccountList", userKey)
        );

        return post("/edu/demandDeposit/inquireDemandDepositAccountList", body);
    }

    /**
     * 2.4.12 계좌 거래내역 조회
     */
    public JsonNode getAccountTransactions(String userKey, String accountNo,
                                           String startDate, String endDate) {
        log.debug("SSAFY 계좌 거래내역 조회: accountNo={}, {}~{}", accountNo, startDate, endDate);

        Map<String, Object> body = new HashMap<>();
        body.put("Header", headerBuilder.build("inquireTransactionHistoryList", userKey));
        body.put("accountNo", accountNo);
        body.put("startDate", startDate);
        body.put("endDate", endDate);
        body.put("transactionType", "A"); // A: 전체

        return post("/edu/demandDeposit/inquireTransactionHistoryList", body);
    }

    /**
     * 2.4.2 계좌 상품 목록 조회 (accountTypeUniqueNo 획득용)
     */
    public JsonNode getAccountProductList() {
        Map<String, Object> body = Map.of(
            "Header", headerBuilder.build("inquireDemandDepositList")
        );
        return post("/edu/demandDeposit/inquireDemandDepositList", body);
    }

    /**
     * 2.4.3 계좌 생성
     */
    public JsonNode createAccount(String userKey, String accountTypeUniqueNo) {
        Map<String, Object> body = new HashMap<>();
        body.put("Header", headerBuilder.build("createDemandDepositAccount", userKey));
        body.put("accountTypeUniqueNo", accountTypeUniqueNo);
        return post("/edu/demandDeposit/createDemandDepositAccount", body);
    }

    /**
     * 2.4.9 계좌 입금
     */
    public JsonNode depositAccount(String userKey, String accountNo, long amount) {
        Map<String, Object> body = new HashMap<>();
        body.put("Header", headerBuilder.build("updateDemandDepositAccountDeposit", userKey));
        body.put("accountNo", accountNo);
        body.put("transactionBalance", String.valueOf(amount));
        body.put("transactionSummary", "시딩 초기 입금");
        return post("/edu/demandDeposit/updateDemandDepositAccountDeposit", body);
    }

    /**
     * 2.8.5 카드 상품 목록 조회 (cardUniqueNo 획득용)
     */
    public JsonNode getCardProductList() {
        Map<String, Object> body = Map.of(
            "Header", headerBuilder.build("inquireCreditCardList")
        );
        return post("/edu/creditCard/inquireCreditCardList", body);
    }

    /**
     * 2.8.6 카드 생성
     */
    public JsonNode createCard(String userKey, String cardUniqueNo, String accountNo) {
        Map<String, Object> body = new HashMap<>();
        body.put("Header", headerBuilder.build("createCreditCard", userKey));
        body.put("cardUniqueNo", cardUniqueNo);
        body.put("withdrawalAccountNo", accountNo);
        body.put("withdrawalDate", "4"); // 목요일
        return post("/edu/creditCard/createCreditCard", body);
    }

    /**
     * 2.8.8 가맹점 목록 조회
     */
    public JsonNode getMerchantList() {
        Map<String, Object> body = Map.of(
            "Header", headerBuilder.build("inquireMerchantList")
        );
        return post("/edu/creditCard/inquireMerchantList", body);
    }

    /**
     * 2.8.9 카드 결제
     */
    public JsonNode payCard(String userKey, String cardNo, String cvc, long merchantId, long amount) {
        Map<String, Object> body = new HashMap<>();
        body.put("Header", headerBuilder.build("createCreditCardTransaction", userKey));
        body.put("cardNo", cardNo);
        body.put("cvc", cvc);
        body.put("merchantId", String.valueOf(merchantId));
        body.put("paymentBalance", String.valueOf(amount));
        return post("/edu/creditCard/createCreditCardTransaction", body);
    }

    /**
     * 2.8.1 카드 카테고리 목록 조회
     */
    public JsonNode getCardCategoryList() {
        log.debug("SSAFY 카드 카테고리 목록 조회");

        Map<String, Object> body = Map.of(
            "Header", headerBuilder.build("inquireCategoryList")
        );

        return post("/edu/creditCard/inquireCategoryList", body);
    }

    /**
     * 2.8.7 내 카드 목록 조회
     */
    public JsonNode getCardList(String userKey) {
        log.debug("SSAFY 카드 목록 조회: userKey={}", userKey);

        Map<String, Object> body = Map.of(
            "Header", headerBuilder.build("inquireSignUpCreditCardList", userKey)
        );

        return post("/edu/creditCard/inquireSignUpCreditCardList", body);
    }

    /**
     * 2.8.10 카드 결제 내역 조회
     */
    public JsonNode getCardTransactions(String userKey, String cardNo, String cvc,
                                        String startDate, String endDate) {
        log.debug("SSAFY 카드 결제내역 조회: cardNo={}, {}~{}", cardNo, startDate, endDate);

        Map<String, Object> body = new HashMap<>();
        body.put("Header", headerBuilder.build("inquireCreditCardTransactionList", userKey));
        body.put("cardNo", cardNo);
        body.put("cvc", cvc);
        body.put("startDate", startDate);
        body.put("endDate", endDate);

        return post("/edu/creditCard/inquireCreditCardTransactionList", body);
    }

    private JsonNode post(String uri, Object body) {
        try {
            return ssafyRestClient.post()
                    .uri(uri)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(JsonNode.class);
        } catch (RestClientException e) {
            log.error("SSAFY API 호출 실패: uri={}", uri, e);
            throw new BusinessException(ErrorCode.EXTERNAL_SERVER_ERROR);
        }
    }
}
