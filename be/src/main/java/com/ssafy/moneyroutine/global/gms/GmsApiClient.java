package com.ssafy.moneyroutine.global.gms;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.moneyroutine.global.error.ErrorCode;
import com.ssafy.moneyroutine.global.error.exception.BusinessException;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
public class GmsApiClient {

    private final RestClient gmsRestClient;
    private final ObjectMapper objectMapper;

    @Value("${gms.model}")
    private String model;

    public GmsApiClient(@Qualifier("gmsRestClient") RestClient gmsRestClient,
                        ObjectMapper objectMapper) {
        this.gmsRestClient = gmsRestClient;
        this.objectMapper = objectMapper;
    }

    /**
     * Gemini에 텍스트 프롬프트를 전송하고 응답 텍스트를 반환합니다.
     */
    public String call(String prompt) {
        Map<String, Object> request = Map.of(
                "contents", List.of(Map.of(
                        "parts", List.of(Map.of("text", prompt))
                )),
                "generationConfig", Map.of(
                        "temperature", 0.7,
                        "maxOutputTokens", 2048
                )
        );

        try {
            String endpoint = "/models/" + model + ":generateContent";
            Map<String, Object> response = gmsRestClient.post()
                    .uri(endpoint)
                    .body(request)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> candidates =
                    (List<Map<String, Object>>) response.get("candidates");
            @SuppressWarnings("unchecked")
            Map<String, Object> content =
                    (Map<String, Object>) candidates.get(0).get("content");
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> parts =
                    (List<Map<String, Object>>) content.get("parts");

            String result = (String) parts.get(0).get("text");
            log.debug("GMS 응답 수신: {}자", result.length());
            return result;

        } catch (Exception e) {
            log.error("GMS API 호출 실패: {}", e.getMessage());
            throw new BusinessException(ErrorCode.EXTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Gemini에 JSON 응답을 요청하고 Map으로 파싱하여 반환합니다.
     * 프롬프트에 JSON 형식 요청이 포함되어야 합니다.
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> callJson(String prompt) {
        String raw = call(prompt);
        try {
            // 마크다운 코드블록 제거
            String cleaned = raw.trim()
                    .replaceAll("(?s)```json\\s*", "")
                    .replaceAll("(?s)```\\s*", "")
                    .trim();
            return objectMapper.readValue(cleaned, new TypeReference<>() {});
        } catch (Exception e) {
            log.error("GMS JSON 파싱 실패: raw={}", raw);
            throw new BusinessException(ErrorCode.EXTERNAL_SERVER_ERROR);
        }
    }
}
