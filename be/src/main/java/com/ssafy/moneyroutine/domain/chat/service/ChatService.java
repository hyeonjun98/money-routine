package com.ssafy.moneyroutine.domain.chat.service;

import com.ssafy.moneyroutine.domain.chat.dto.request.ChatRequestDto;
import com.ssafy.moneyroutine.domain.chat.dto.response.ChatResponseDto;
import com.ssafy.moneyroutine.domain.member.entity.Member;
import com.ssafy.moneyroutine.domain.member.repository.MemberRepository;
import com.ssafy.moneyroutine.domain.transaction.entity.Transaction;
import com.ssafy.moneyroutine.domain.transaction.repository.TransactionRepository;
import com.ssafy.moneyroutine.global.error.ErrorCode;
import com.ssafy.moneyroutine.global.error.exception.BusinessException;
import com.ssafy.moneyroutine.global.gms.GmsApiClient;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private final MemberRepository memberRepository;
    private final TransactionRepository transactionRepository;
    private final ChatPeriodInterpreter chatPeriodInterpreter;
    private final GmsApiClient gmsApiClient;

    private static final Map<String, String> CATEGORY_NAMES = Map.of(
            "CG-9ca85f66311a23d", "생활",
            "CG-4fa85f6455cad4a", "교통",
            "CG-4fa85f6425ad1d3", "대형마트",
            "CG-3fa85f6425e811e", "주유",
            "CG-7fa85f6425bc311", "통신",
            "CG-8fa85f6425e1123", "해외",
            "CG-6dd85f6425ez11o", "교육/육아"
    );

    @Transactional(readOnly = true)
    public ChatResponseDto chat(Long memberId, ChatRequestDto request) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND_MEMBER));

        ChatPeriod period = chatPeriodInterpreter.resolve(request.message(), LocalDate.now());
        LocalDate startDate = period.startDate();
        LocalDate endDate = period.endDate();

        List<Transaction> transactions = transactionRepository
                .findAllByMemberIdAndTransactionDateBetweenOrderByTransactionDateDescTransactionTimeDesc(
                        memberId, startDate, endDate);

        log.debug("AI chat request: memberId={}, period={}, {}~{}, txCount={}, message={}",
                memberId, period.description(), startDate, endDate, transactions.size(), request.message());

        String prompt = buildChatPrompt(member.getNickname(), transactions, period, request.message());
        String reply = gmsApiClient.call(prompt);

        return ChatResponseDto.of(reply);
    }

    private String buildChatPrompt(String nickname, List<Transaction> transactions,
                                   ChatPeriod period, String userMessage) {
        StringBuilder sb = new StringBuilder();
        sb.append("당신은 차분하고 실용적인 AI 소비 상담사입니다. ");
        sb.append("사용자의 실제 소비 데이터를 기반으로 구체적이고 실행 가능한 답변을 제공합니다.\n\n");

        sb.append(String.format("[사용자 정보]\n닉네임: %s\n\n", nickname));
        sb.append(String.format("[조회 기간]\n- 해석: %s\n- 범위: %s ~ %s\n\n",
                period.description(), period.startDate(), period.endDate()));

        if (transactions.isEmpty()) {
            sb.append("[소비 데이터]\n해당 기간에 조회 가능한 결제 내역이 없습니다.\n\n");
        } else {
            long totalSpent = transactions.stream().mapToLong(Transaction::getAmount).sum();
            sb.append(String.format("[소비 데이터 요약] (%s ~ %s)\n", period.startDate(), period.endDate()));
            sb.append(String.format("- 총 지출: %,d원 (%d건)\n", totalSpent, transactions.size()));

            Map<String, Long> categoryAmounts = new LinkedHashMap<>();
            for (Transaction t : transactions) {
                String cat = t.getCategoryId() != null
                        ? CATEGORY_NAMES.getOrDefault(t.getCategoryId(), "기타")
                        : "기타";
                categoryAmounts.merge(cat, t.getAmount(), Long::sum);
            }
            sb.append("- 카테고리별 지출\n");
            categoryAmounts.entrySet().stream()
                    .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                    .forEach(e -> sb.append(String.format("  - %s: %,d원\n", e.getKey(), e.getValue())));

            Map<String, Long> merchantAmounts = new HashMap<>();
            for (Transaction t : transactions) {
                if (t.getMerchantName() != null) {
                    merchantAmounts.merge(t.getMerchantName(), t.getAmount(), Long::sum);
                }
            }
            sb.append("- 많이 쓴 가맹점 TOP 5\n");
            merchantAmounts.entrySet().stream()
                    .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                    .limit(5)
                    .forEach(e -> sb.append(String.format("  - %s: %,d원\n", e.getKey(), e.getValue())));

            sb.append("\n");
        }

        sb.append("[사용자 질문]\n").append(userMessage).append("\n\n");
        sb.append("반드시 위 데이터 안에서만 판단하고, 숫자는 데이터와 일치하게 설명하세요. ");
        sb.append("행동 가능한 개선 방안을 2~3개 제안하세요.");

        return sb.toString();
    }
}

