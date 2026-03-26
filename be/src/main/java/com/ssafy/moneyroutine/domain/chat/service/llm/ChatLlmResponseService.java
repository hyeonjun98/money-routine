package com.ssafy.moneyroutine.domain.chat.service.llm;

import com.ssafy.moneyroutine.domain.chat.entity.ChatIntent;
import com.ssafy.moneyroutine.domain.chat.entity.ChatPaymentContext;
import com.ssafy.moneyroutine.domain.chat.service.payment.ChatPaymentContextJsonBuilder;
import com.ssafy.moneyroutine.global.error.exception.BusinessException;
import com.ssafy.moneyroutine.global.gms.GmsApiClient;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatLlmResponseService {

    private static final Pattern NUMBER_PATTERN = Pattern.compile("\\d[\\d,]*(?:\\.\\d+)?%?");

    private final GmsApiClient gmsApiClient;
    private final ChatPaymentContextJsonBuilder chatPaymentContextJsonBuilder;

    public String generate(
            ChatIntent intent,
            ChatPaymentContext context,
            String userMessage,
            String deterministicReply
    ) {
        if (!context.dataAvailable()) {
            return "해당 기간 조회 불가";
        }

        String prompt = buildPrompt(intent, context, userMessage, deterministicReply);
        try {
            String raw = gmsApiClient.call(prompt);
            String sanitized = sanitizePlainText(raw);

            if (sanitized.isBlank()) {
                return deterministicReply;
            }

            if (!isNumericConsistent(deterministicReply, sanitized)) {
                log.warn("Chat LLM numeric mismatch detected. Falling back to deterministic reply.");
                return deterministicReply;
            }

            return sanitized;
        } catch (BusinessException e) {
            log.warn("Chat LLM call failed. Falling back to deterministic reply.");
            return deterministicReply;
        } catch (Exception e) {
            log.warn("Chat LLM post-processing failed. Falling back to deterministic reply.", e);
            return deterministicReply;
        }
    }

    private String buildPrompt(
            ChatIntent intent,
            ChatPaymentContext context,
            String userMessage,
            String deterministicReply
    ) {
        String contextJson = chatPaymentContextJsonBuilder.build(context);
        String intentType = intent == null || intent.type() == null
                ? "ADVICE" : intent.type().name();
        String safeUserMessage = userMessage == null ? "" : userMessage;
        boolean adviceIntent = "ADVICE".equals(intentType);

        String lengthRule = adviceIntent
                ? "4) ADVICE 의도는 한국어 6~9문장으로 작성하고, '진단/근거1/근거2/근거3/행동1/행동2/행동3/추적' 흐름을 유지한다."
                : "4) 답변은 한국어 2~4문장으로 간결하게 작성한다.";
        String toneRule = adviceIntent
                ? "5) ADVICE 의도는 비난형 표현을 쓰지 말고 중립적 코칭 톤으로 작성한다."
                : "5) 데이터가 없으면 정확히 \"해당 기간 조회 불가\"만 출력한다.";
        String noDataRule = adviceIntent
                ? "6) 데이터가 없으면 정확히 \"해당 기간 조회 불가\"만 출력한다."
                : "";

        return """
                너는 개인화 소비 상담 챗봇의 응답 생성기다.
                아래 규칙을 반드시 지켜라.
                1) 반드시 일반 텍스트로만 답변한다. 마크다운 문법(#, *, -, 백틱, 표, 코드블록)을 사용하지 않는다.
                2) 백엔드 확정 응답에 포함된 모든 수치(금액, 건수, 비율)는 그대로 유지한다.
                3) 새로운 수치를 추정하거나 추가하지 않는다.
                %s
                %s
                %s

                [사용자 질의]
                %s

                [의도]
                %s

                [기간]
                %s

                [백엔드 확정 응답]
                %s

                [분석 결과 JSON]
                %s
                """.formatted(
                lengthRule,
                toneRule,
                noDataRule,
                safeUserMessage,
                intentType,
                context.period().description(),
                deterministicReply,
                contextJson
        );
    }

    private String sanitizePlainText(String raw) {
        if (raw == null || raw.isBlank()) {
            return "";
        }

        String text = raw.trim();
        text = text.replace("\r\n", "\n").replace('\r', '\n');
        text = text.replace("```json", "").replace("```", "");
        text = text.replaceAll("(?m)^\\s{0,3}#{1,6}\\s*", "");
        text = text.replaceAll("(?m)^\\s*[-*+]\\s+", "");
        text = text.replaceAll("(?m)^\\s*\\d+\\.\\s+", "");
        text = text.replaceAll("\\[(.+?)]\\((.+?)\\)", "$1");
        text = text.replaceAll("\\*\\*(.+?)\\*\\*", "$1");
        text = text.replaceAll("__(.+?)__", "$1");
        text = text.replaceAll("`(.+?)`", "$1");
        text = text.replace("*", "").replace("_", "");

        return Arrays.stream(text.split("\\n"))
                .map(line -> line.replaceAll("\\s{2,}", " ").trim())
                .filter(line -> !line.isBlank())
                .collect(Collectors.joining("\n"))
                .trim();
    }

    private boolean isNumericConsistent(String deterministicReply, String llmReply) {
        Set<String> deterministicNumbers = extractNormalizedNumbers(deterministicReply);
        if (deterministicNumbers.isEmpty()) {
            return true;
        }

        Set<String> llmNumbers = extractNormalizedNumbers(llmReply);
        return llmNumbers.containsAll(deterministicNumbers) && deterministicNumbers.containsAll(llmNumbers);
    }

    private Set<String> extractNormalizedNumbers(String text) {
        Set<String> numbers = new LinkedHashSet<>();
        if (text == null || text.isBlank()) {
            return numbers;
        }

        Matcher matcher = NUMBER_PATTERN.matcher(text);
        while (matcher.find()) {
            String token = matcher.group();
            String normalized = normalizeNumberToken(token);
            if (!normalized.isBlank()) {
                numbers.add(normalized);
            }
        }

        return numbers;
    }

    private String normalizeNumberToken(String token) {
        if (token == null || token.isBlank()) {
            return "";
        }

        boolean percent = token.endsWith("%");
        String numberOnly = percent ? token.substring(0, token.length() - 1) : token;
        numberOnly = numberOnly.replace(",", "");

        try {
            BigDecimal decimal = new BigDecimal(numberOnly);
            String normalized = decimal.stripTrailingZeros().toPlainString();
            return percent ? normalized + "%" : normalized;
        } catch (NumberFormatException e) {
            return token.trim();
        }
    }
}
