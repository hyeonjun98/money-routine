package com.ssafy.moneyroutine.domain.chat.service;

import com.ssafy.moneyroutine.domain.chat.dto.request.ChatRequestDto;
import com.ssafy.moneyroutine.domain.chat.dto.response.ChatResponseDto;
import com.ssafy.moneyroutine.domain.chat.entity.ChatIntent;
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
        ChatPeriod resolvedPeriod = chatPeriodInterpreter.resolve(request.message(), today);
        ChatPeriod period = limitToRecentWindow(resolvedPeriod, today);
        ChatPaymentContext context = chatPaymentContextService.build(memberId, period);
        ChatIntent intent = chatIntentClassifier.classify(request.message());

        log.debug("AI chat request: memberId={}, period={}, intent={}, confidence={}, dataAvailable={}, txCount={}, message={}",
                memberId,
                period.description(),
                intent.type(),
                intent.confidence(),
                context.dataAvailable(),
                context.summary().totalCount(),
                request.message());

        if (!context.dataAvailable()) {
            return ChatResponseDto.of("해당 기간 조회 불가");
        }

        String deterministicReply = chatResponseStrategyRouter.respond(intent, context, request.message());
        String reply = chatLlmResponseService.generate(
                intent,
                context,
                request.message(),
                deterministicReply
        );

        return ChatResponseDto.of(reply);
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
}
