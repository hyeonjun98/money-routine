package com.ssafy.moneyroutine.domain.chat.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatRequestDto(
        @Schema(description = "사용자 메시지", example = "이번 달 배달음식에 얼마 썼어?")
        @NotBlank(message = "메시지를 입력해주세요.")
        @Size(max = 500, message = "메시지는 500자 이하여야 합니다.")
        String message
) {}
