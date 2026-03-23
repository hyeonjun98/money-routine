package com.ssafy.moneyroutine.domain.chat.entity;

public record ChatIntent(
        ChatIntentType type,
        double confidence,
        String reason
) {
    public static ChatIntent of(ChatIntentType type, double confidence, String reason) {
        return new ChatIntent(type, confidence, reason);
    }
}
