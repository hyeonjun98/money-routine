package com.ssafy.moneyroutine.domain.chat.service.intent;

import com.ssafy.moneyroutine.domain.chat.entity.ChatIntent;
import com.ssafy.moneyroutine.domain.chat.entity.ChatIntentType;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class ChatIntentClassifier {

    // 각 의도 분류별 매칭 키워드 리스트
    private static final List<String> BOT_INTRO_KEYWORDS = List.of(
            "너는 누구", "너 누구", "네가 뭐하는", "네가 뭐 하는", "네가 하는 일",
            "뭐하는 지", "무엇을 할 수", "무슨 기능", "어떤 기능",
            "자기소개", "챗봇 소개", "봇 소개", "도움을 줄 수",
            "what can you do", "who are you", "introduce yourself"
    );

    private static final List<String> OVERSPENDING_KEYWORDS = List.of(
            "과소비", "이상 패턴", "이상치", "급증", "지출 급증",
            "overspend", "outlier", "anomaly"
    );

    private static final List<String> ADVICE_KEYWORDS = List.of(
            "소비 조언", "지출 조언", "소비 습관", "습관 개선",
            "예산 관리", "절약 팁", "관리 방법",
            "spending advice", "budget advice"
    );

    private static final List<String> TREND_KEYWORDS = List.of(
            "추이", "흐름", "변화", "증가", "감소", "오르는", "내리는", "trend"
    );

    private static final List<String> MONTHLY_KEYWORDS = List.of(
            "월별", "매달", "월간", "월 기준", "month by month", "monthly"
    );

    private static final List<String> CATEGORY_KEYWORDS = List.of(
            "카테고리", "분야", "항목", "비중",
            "교통", "생활", "외식", "주유", "통신", "교육", "category"
    );

    private static final List<String> TOTAL_KEYWORDS = List.of(
            "총액", "전체 지출", "총 지출", "총 결제", "지출 합계",
            "얼마 썼", "얼마 사용", "이번 달 얼마",
            "total spending", "total expense", "total payment", "how much spent", "spending"
    );

    private static final List<String> SMALLTALK_KEYWORDS = List.of(
            "안녕", "안녕하세요", "반가워", "하이", "헤이",
            "hello", "hi", "hey", "고마워", "감사", "잘 지내", "좋은 아침", "좋은 저녁"
    );

    private static final List<String> OUT_OF_DOMAIN_KEYWORDS = List.of(
            "날씨", "뉴스", "스포츠", "축구", "야구", "주식",
            "코딩", "프로그래밍", "번역", "요리", "여행", "영화", "게임",
            "역사", "수학", "과학", "정치", "연예", "음악",
            "weather", "news", "sports", "stock", "coding", "programming",
            "translate", "recipe", "travel", "movie", "game"
    );

    // 키워드 매칭을 통해 의도 분류 우선순위에 따라 사용자 의도를 결정
    // 타 도메인에 대한 질문을 마지막에 배치하여 관련 없는 질문을 차단
    public ChatIntent classify(String message) {
        String text = normalize(message);

        if (containsAny(text, BOT_INTRO_KEYWORDS)) {
            return ChatIntent.of(ChatIntentType.BOT_INTRO, 0.98, "bot intro keyword");
        }
        if (containsAny(text, OVERSPENDING_KEYWORDS)) {
            return ChatIntent.of(ChatIntentType.OVERSPENDING, 0.95, "overspending keyword");
        }
        if (containsAny(text, ADVICE_KEYWORDS)) {
            return ChatIntent.of(ChatIntentType.ADVICE, 0.90, "advice keyword");
        }
        if (containsAny(text, TREND_KEYWORDS)) {
            return ChatIntent.of(ChatIntentType.TREND, 0.90, "trend keyword");
        }
        if (containsAny(text, MONTHLY_KEYWORDS)) {
            return ChatIntent.of(ChatIntentType.MONTHLY, 0.85, "monthly keyword");
        }
        if (containsAny(text, CATEGORY_KEYWORDS)) {
            return ChatIntent.of(ChatIntentType.CATEGORY, 0.85, "category keyword");
        }
        if (containsAny(text, TOTAL_KEYWORDS)) {
            return ChatIntent.of(ChatIntentType.TOTAL, 0.80, "total keyword");
        }
        if (containsAny(text, SMALLTALK_KEYWORDS)) {
            return ChatIntent.of(ChatIntentType.SMALLTALK, 0.95, "smalltalk keyword");
        }
        if (containsAny(text, OUT_OF_DOMAIN_KEYWORDS)) {
            return ChatIntent.of(ChatIntentType.OUT_OF_DOMAIN, 0.95, "out-of-domain keyword");
        }

        return ChatIntent.of(ChatIntentType.OUT_OF_DOMAIN, 0.40, "unknown fallback");
    }

    private String normalize(String message) {
        if (message == null || message.isBlank()) {
            return "";
        }
        return message.toLowerCase(Locale.ROOT)
                .replaceAll("[\\p{Punct}]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private boolean containsAny(String text, List<String> keywords) {
        if (text.isBlank()) {
            return false;
        }
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }
}
