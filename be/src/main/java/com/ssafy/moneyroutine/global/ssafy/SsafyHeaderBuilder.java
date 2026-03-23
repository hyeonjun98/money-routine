package com.ssafy.moneyroutine.global.ssafy;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SsafyHeaderBuilder {

    private final SsafyApiProperties properties;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HHmmss");

    /**
     * userKey 없이 헤더 생성 (관리자 API 용도 - 회원 생성, 카테고리 조회 등)
     */
    public SsafyApiHeader build(String apiName) {
        return build(apiName, null);
    }

    /**
     * userKey 포함 헤더 생성 (사용자 API 용도 - 계좌/카드/거래내역 조회 등)
     */
    public SsafyApiHeader build(String apiName, String userKey) {
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Seoul"));
        return SsafyApiHeader.builder()
                .apiName(apiName)
                .transmissionDate(now.format(DATE_FMT))
                .transmissionTime(now.format(TIME_FMT))
                .institutionCode(properties.getInstitutionCode())
                .fintechAppNo(properties.getFintechAppNo())
                .apiServiceCode(apiName)
                .institutionTransactionUniqueNo(generateUniqueNo(now))
                .apiKey(properties.getKey())
                .userKey(userKey)
                .build();
    }

    private String generateUniqueNo(LocalDateTime now) {
        String base = now.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = ThreadLocalRandom.current().nextInt(100000, 999999);
        return base + random;
    }
}
