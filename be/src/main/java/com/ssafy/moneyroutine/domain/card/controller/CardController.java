package com.ssafy.moneyroutine.domain.card.controller;

import com.ssafy.moneyroutine.domain.card.dto.request.LinkCardRequestDto;
import com.ssafy.moneyroutine.domain.card.dto.response.AvailableCardDto;
import com.ssafy.moneyroutine.domain.card.dto.response.CardResponseDto;
import com.ssafy.moneyroutine.domain.card.service.CardService;
import com.ssafy.moneyroutine.global.auth.UserDetailsImpl;
import com.ssafy.moneyroutine.global.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "카드", description = "연동 카드 API")
@RestController
@RequestMapping("/api/v1/cards")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;

    @Operation(summary = "연결된 카드 목록 조회")
    @GetMapping
    public ResponseEntity<ApiResponse<List<CardResponseDto>>> getCards(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {

        return ResponseEntity.ok(ApiResponse.success(
                cardService.getCards(userDetails.getMemberId())));
    }

    @Operation(summary = "연결 가능한 카드 목록 조회 (SSAFY에 있지만 아직 연결 안 된 카드)")
    @GetMapping("/available")
    public ResponseEntity<ApiResponse<List<AvailableCardDto>>> getAvailableCards(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {

        return ResponseEntity.ok(ApiResponse.success(
                cardService.getAvailableCards(userDetails.getMemberId())));
    }

    @Operation(summary = "카드 연결 (SSAFY에 이미 있는 카드를 서비스에 연결)")
    @PostMapping("/link")
    public ResponseEntity<ApiResponse<CardResponseDto>> linkCard(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @Valid @RequestBody LinkCardRequestDto request) {

        CardResponseDto card = cardService.linkCard(userDetails.getMemberId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(card));
    }
}
