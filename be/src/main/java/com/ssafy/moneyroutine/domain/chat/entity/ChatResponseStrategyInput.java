package com.ssafy.moneyroutine.domain.chat.entity;

public record ChatResponseStrategyInput(
        ChatIntent intent,
        ChatPaymentContext context,
        String userMessage
) {
}
