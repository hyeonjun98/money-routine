package com.ssafy.moneyroutine.domain.chat.controller;

import com.ssafy.moneyroutine.domain.chat.dto.request.ChatRequestDto;
import com.ssafy.moneyroutine.domain.chat.dto.response.ChatResponseDto;
import com.ssafy.moneyroutine.domain.chat.service.ChatService;
import com.ssafy.moneyroutine.global.auth.UserDetailsImpl;
import com.ssafy.moneyroutine.global.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "AI 소비 상담", description = "소비 데이터 기반 AI 챗봇 API")
@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @Operation(summary = "AI 소비 상담", description = "최근 3개월 소비 데이터를 컨텍스트로 AI와 대화합니다.")
    @PostMapping
    public ResponseEntity<ApiResponse<ChatResponseDto>> chat(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @Valid @RequestBody ChatRequestDto request) {

        ChatResponseDto response = chatService.chat(userDetails.getMemberId(), request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
<<<<<<< Updated upstream

//try {
//    ChatResponseDto response = chatService.chat(userDetails.getMemberId(), request);
//    return ResponseEntity.ok(ApiResponse.success(response));
//} catch (Exception e) {
//    return ResponseEntity.internalServerError()
//            .body(ApiResponse.fail("AI 응답 생성 실패"));
//}
=======
>>>>>>> Stashed changes
