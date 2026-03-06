package com.ssafy.moneyroutine.domain.card.controller;

import com.ssafy.moneyroutine.domain.card.dto.response.CardResponseDto;
import com.ssafy.moneyroutine.domain.card.service.CardService;
import com.ssafy.moneyroutine.global.auth.UserDetailsImpl;
import com.ssafy.moneyroutine.global.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "카드", description = "연동 카드 조회 API")
@RestController
@RequestMapping("/api/v1/cards")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;

    @Operation(summary = "연동 카드 목록 조회")
    @GetMapping
    public ResponseEntity<ApiResponse<List<CardResponseDto>>> getCards(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {

        List<CardResponseDto> cards = cardService.getCards(userDetails.getMemberId());
        return ResponseEntity.ok(ApiResponse.success(cards));
    }
}
