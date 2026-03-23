package com.ssafy.moneyroutine.domain.chat.service.intent;

import java.util.regex.Pattern;

import com.ssafy.moneyroutine.domain.chat.entity.ChatIntent;
import com.ssafy.moneyroutine.domain.chat.entity.ChatIntentType;
import org.springframework.stereotype.Component;

@Component
public class ChatIntentClassifier {

    private static final Pattern OVERSPENDING_PATTERN =
            Pattern.compile("(과소비|이상\\s*패턴|이상치|급증|과다|낭비|충동)");
    private static final Pattern ADVICE_PATTERN =
            Pattern.compile("(조언|추천|어떻게|줄일|개선|관리|습관|팁)");
    private static final Pattern TREND_PATTERN =
            Pattern.compile("(추이|흐름|변화|증가|감소|패턴)");
    private static final Pattern MONTHLY_PATTERN =
            Pattern.compile("(월별|달별|매달|월마다)");
    private static final Pattern CATEGORY_PATTERN =
            Pattern.compile("(카테고리|분야|항목|생활|교통|대형마트|주유|통신|해외|교육|육아)");
    private static final Pattern TOTAL_PATTERN =
            Pattern.compile("(총액|총\\s*지출|전체\\s*지출|합계|총\\s*결제|얼마\\s*썼|지출\\s*얼마)");

    public ChatIntent classify(String message) {
        String text = message == null ? "" : message;

        if (OVERSPENDING_PATTERN.matcher(text).find()) {
            return ChatIntent.of(ChatIntentType.OVERSPENDING, 0.95, "overspending keyword");
        }
        if (ADVICE_PATTERN.matcher(text).find()) {
            return ChatIntent.of(ChatIntentType.ADVICE, 0.9, "advice keyword");
        }
        if (TREND_PATTERN.matcher(text).find()) {
            return ChatIntent.of(ChatIntentType.TREND, 0.9, "trend keyword");
        }
        if (MONTHLY_PATTERN.matcher(text).find()) {
            return ChatIntent.of(ChatIntentType.MONTHLY, 0.85, "monthly keyword");
        }
        if (CATEGORY_PATTERN.matcher(text).find()) {
            return ChatIntent.of(ChatIntentType.CATEGORY, 0.85, "category keyword");
        }
        if (TOTAL_PATTERN.matcher(text).find()) {
            return ChatIntent.of(ChatIntentType.TOTAL, 0.8, "total keyword");
        }

        return ChatIntent.of(ChatIntentType.ADVICE, 0.5, "default fallback");
    }
}
