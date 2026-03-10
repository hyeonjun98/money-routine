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
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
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

        // 최근 3개월 거래내역 컨텍스트 구성
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusMonths(3);
        List<Transaction> transactions = transactionRepository
                .findAllByMemberIdAndTransactionDateBetweenOrderByTransactionDateDescTransactionTimeDesc(
                        memberId, startDate, endDate);

        log.debug("AI 상담 요청: memberId={}, 거래{}건, message={}", memberId, transactions.size(), request.message());

        String prompt = buildChatPrompt(member.getNickname(), transactions, startDate, endDate, request.message());
        String reply = gmsApiClient.call(prompt);

        return ChatResponseDto.of(reply);
    }

    private String buildChatPrompt(String nickname, List<Transaction> transactions,
                                   LocalDate startDate, LocalDate endDate, String userMessage) {
        StringBuilder sb = new StringBuilder();
        sb.append("당신은 친절하고 유능한 AI 소비 상담사입니다. ");
        sb.append("사용자의 실제 소비 데이터를 기반으로 구체적이고 실용적인 답변을 제공합니다.\n\n");

        sb.append(String.format("[사용자 정보]\n닉네임: %s\n\n", nickname));

        if (transactions.isEmpty()) {
            sb.append("[소비 데이터]\n최근 3개월 거래 내역이 없습니다.\n\n");
        } else {
            long totalSpent = transactions.stream().mapToLong(Transaction::getAmount).sum();
            sb.append(String.format("[소비 데이터 요약] (%s ~ %s)\n", startDate, endDate));
            sb.append(String.format("- 총 지출: %,d원 (%d건)\n", totalSpent, transactions.size()));

            // 카테고리별 집계
            Map<String, Long> categoryAmounts = new LinkedHashMap<>();
            for (Transaction t : transactions) {
                String cat = t.getCategoryId() != null
                        ? CATEGORY_NAMES.getOrDefault(t.getCategoryId(), "기타")
                        : "기타";
                categoryAmounts.merge(cat, t.getAmount(), Long::sum);
            }
            sb.append("- 카테고리별 지출:\n");
            categoryAmounts.entrySet().stream()
                    .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                    .forEach(e -> sb.append(String.format("  · %s: %,d원\n", e.getKey(), e.getValue())));

            // TOP 5 가맹점
            Map<String, Long> merchantAmounts = new HashMap<>();
            for (Transaction t : transactions) {
                if (t.getMerchantName() != null) {
                    merchantAmounts.merge(t.getMerchantName(), t.getAmount(), Long::sum);
                }
            }
            sb.append("- 많이 쓴 가맹점 TOP 5:\n");
            merchantAmounts.entrySet().stream()
                    .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                    .limit(5)
                    .forEach(e -> sb.append(String.format("  · %s: %,d원\n", e.getKey(), e.getValue())));

            sb.append("\n");
        }

        sb.append("[사용자 질문]\n").append(userMessage).append("\n\n");
        sb.append("위 데이터를 참고해서 친절하고 구체적으로 답변해주세요. ");
        sb.append("수치를 언급할 때는 반드시 실제 데이터를 사용하고, 개선 방향도 함께 제안해주세요.");

        return sb.toString();
    }
}
