package com.ssafy.moneyroutine.domain.chat.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record ChatResponseDto(
        @Schema(description = "AI 응답 메시지")
        String reply
) {
    public static ChatResponseDto of(String reply) {
        return new ChatResponseDto(reply);
    }
}
