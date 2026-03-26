package com.ssafy.moneyroutine.domain.chat.service;

import com.ssafy.moneyroutine.domain.chat.dto.request.ChatRequestDto;
import com.ssafy.moneyroutine.domain.chat.dto.response.ChatResponseDto;
import com.ssafy.moneyroutine.domain.chat.entity.ChatIntent;
import com.ssafy.moneyroutine.domain.chat.entity.ChatIntentType;
import com.ssafy.moneyroutine.domain.chat.entity.ChatPaymentContext;
import com.ssafy.moneyroutine.domain.chat.entity.ChatPeriod;
import com.ssafy.moneyroutine.domain.chat.service.intent.ChatIntentClassifier;
import com.ssafy.moneyroutine.domain.chat.service.intent.ChatResponseStrategyRouter;
import com.ssafy.moneyroutine.domain.chat.service.llm.ChatLlmResponseService;
import com.ssafy.moneyroutine.domain.chat.service.payment.ChatPaymentContextService;
import com.ssafy.moneyroutine.domain.chat.service.period.ChatPeriodInterpreter;
import com.ssafy.moneyroutine.domain.member.repository.MemberRepository;
import com.ssafy.moneyroutine.global.error.ErrorCode;
import com.ssafy.moneyroutine.global.error.exception.BusinessException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private static final int MAX_CONTEXT_MONTHS = 6;

    private final MemberRepository memberRepository;
    private final ChatPeriodInterpreter chatPeriodInterpreter;
    private final ChatPaymentContextService chatPaymentContextService;
    private final ChatIntentClassifier chatIntentClassifier;
    private final ChatResponseStrategyRouter chatResponseStrategyRouter;
    private final ChatLlmResponseService chatLlmResponseService;

    @Transactional(readOnly = true)
    public ChatResponseDto chat(Long memberId, ChatRequestDto request) {
        memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_MEMBER));

        LocalDate today = LocalDate.now();
        String message = request.message();
        ChatIntent intent = chatIntentClassifier.classify(message);

        ChatPeriod resolvedPeriod = chatPeriodInterpreter.resolve(message, today);
        ChatPeriod period = limitToRecentWindow(resolvedPeriod, today);

        if (!requiresPaymentContext(intent.type())) {
            ChatPaymentContext emptyContext = ChatPaymentContext.empty(period);
            String directReply = chatResponseStrategyRouter.respond(intent, emptyContext, message);

            log.debug("AI chat request: memberId={}, period={}, intent={}, confidence={}, dataAvailable=false, txCount=0, message={}",
                    memberId,
                    period.description(),
                    intent.type(),
                    intent.confidence(),
                    message);

            return ChatResponseDto.of(formatForDisplay(directReply));
        }

        ChatPaymentContext context = chatPaymentContextService.build(memberId, period);

        log.debug("AI chat request: memberId={}, period={}, intent={}, confidence={}, dataAvailable={}, txCount={}, message={}",
                memberId,
                period.description(),
                intent.type(),
                intent.confidence(),
                context.dataAvailable(),
                context.summary().totalCount(),
                message);

        if (!context.dataAvailable()) {
            return ChatResponseDto.of("해당 기간 조회 불가");
        }

        // 사용자 의도 분석을 통해 요구에 대응할 수 있는 결과 메시지 반환
        String deterministicReply = chatResponseStrategyRouter.respond(intent, context, message);
        // 결과 메시지를 기반으로 LLM 응답 생성
        String reply = chatLlmResponseService.generate(intent, context, message, deterministicReply);

        return ChatResponseDto.of(formatForDisplay(reply));
    }

    private boolean requiresPaymentContext(ChatIntentType type) {
        if (type == null) {
            return true;
        }
        return switch (type) {
            case TOTAL, MONTHLY, TREND, CATEGORY, OVERSPENDING, ADVICE -> true;
            case SMALLTALK, BOT_INTRO, OUT_OF_DOMAIN -> false;
        };
    }

    private ChatPeriod limitToRecentWindow(ChatPeriod requestedPeriod, LocalDate today) {
        LocalDate earliestAllowedDate = today.minusMonths(MAX_CONTEXT_MONTHS);
        LocalDate limitedStartDate = requestedPeriod.startDate().isBefore(earliestAllowedDate)
                ? earliestAllowedDate : requestedPeriod.startDate();
        LocalDate limitedEndDate = requestedPeriod.endDate().isAfter(today)
                ? today : requestedPeriod.endDate();

        if (limitedStartDate.isAfter(limitedEndDate)) {
            return new ChatPeriod(
                    earliestAllowedDate,
                    today,
                    "최근 " + MAX_CONTEXT_MONTHS + "개월(조회 제한)"
            );
        }

        if (limitedStartDate.equals(requestedPeriod.startDate())
                && limitedEndDate.equals(requestedPeriod.endDate())) {
            return requestedPeriod;
        }

        return new ChatPeriod(
                limitedStartDate,
                limitedEndDate,
                requestedPeriod.description() + " (최근 " + MAX_CONTEXT_MONTHS + "개월 범위로 제한)"
        );
    }

    private String formatForDisplay(String raw) {
        if (raw == null || raw.isBlank()) {
            return "";
        }

        String normalized = raw
                .replace("\r\n", "\n")
                .replace('\r', '\n')
                .replaceAll("(?<=[.!?])\\s+(?=[^\\n])", "\n")
                .replaceAll("\\n{3,}", "\n\n");

        String text = Arrays.stream(normalized.split("\\n"))
                .map(line -> line.replaceAll("\\s{2,}", " ").trim())
                .filter(line -> !line.isBlank())
                .collect(Collectors.joining("\n"))
                .trim();

        return text.replaceAll("\\n{3,}", "\n\n");
    }
}
