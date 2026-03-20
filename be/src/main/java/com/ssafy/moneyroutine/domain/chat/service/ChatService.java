package com.ssafy.moneyroutine.domain.chat.service;

import com.ssafy.moneyroutine.domain.chat.dto.request.ChatRequestDto;
import com.ssafy.moneyroutine.domain.chat.dto.response.ChatResponseDto;
import com.ssafy.moneyroutine.domain.member.entity.Member;
import com.ssafy.moneyroutine.domain.member.repository.MemberRepository;
import com.ssafy.moneyroutine.global.error.ErrorCode;
import com.ssafy.moneyroutine.global.error.exception.BusinessException;
import com.ssafy.moneyroutine.global.gms.GmsApiClient;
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
    private final ChatPaymentContextJsonBuilder chatPaymentContextJsonBuilder;
    private final GmsApiClient gmsApiClient;

    @Transactional(readOnly = true)
    public ChatResponseDto chat(Long memberId, ChatRequestDto request) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_MEMBER));

        LocalDate today = LocalDate.now();
        ChatPeriod resolvedPeriod = chatPeriodInterpreter.resolve(request.message(), today);
        ChatPeriod period = limitToRecentWindow(resolvedPeriod, today);
        ChatPaymentContext context = chatPaymentContextService.build(memberId, period);
        String contextJson = chatPaymentContextJsonBuilder.build(context);

        log.debug("AI chat request: memberId={}, period={}, dataAvailable={}, txCount={}, message={}",
                memberId,
                period.description(),
                context.dataAvailable(),
                context.summary().totalCount(),
                request.message());

        String prompt = buildChatPrompt(member.getNickname(), period, contextJson, context.dataAvailable(),
                request.message());
        String reply = gmsApiClient.call(prompt);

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

    private String buildChatPrompt(String nickname, ChatPeriod period, String paymentContextJson,
                                   boolean dataAvailable, String userMessage) {
        StringBuilder sb = new StringBuilder();
        sb.append("당신은 개인화 소비 습관 개선을 돕는 금융 상담 AI입니다.\n");
        sb.append("응답은 반드시 제공된 PAYMENT_CONTEXT_JSON 데이터만 기반으로 작성하세요.\n");
        sb.append("총액/월별/카테고리 등 수치는 JSON 값과 정확히 일치해야 합니다.\n\n");

        sb.append("[사용자 정보]\n");
        sb.append("- nickname: ").append(nickname).append('\n');
        sb.append('\n');

        sb.append("[해석된 기간]\n");
        sb.append("- interpretation: ").append(period.description()).append('\n');
        sb.append("- startDate: ").append(period.startDate()).append('\n');
        sb.append("- endDate: ").append(period.endDate()).append('\n');
        sb.append('\n');

        sb.append("[PAYMENT_CONTEXT_JSON]\n");
        sb.append(paymentContextJson).append('\n').append('\n');

        if (!dataAvailable) {
            sb.append("중요: 해당 기간에는 조회 가능한 결제 데이터가 없습니다. ");
            sb.append("분석 시도 대신 조회 불가 안내를 명확히 답변하세요.\n\n");
        }

        sb.append("[사용자 질문]\n");
        sb.append(userMessage).append('\n');

        return sb.toString();
    }
}

