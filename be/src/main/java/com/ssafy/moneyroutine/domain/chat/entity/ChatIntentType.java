package com.ssafy.moneyroutine.domain.chat.entity;

public enum ChatIntentType {
    SMALLTALK,               // 단순 잡담이나 가벼운 인사
    BOT_INTRO,               // 챗봇 자기소개
    OUT_OF_DOMAIN,           // 도메인 외 질문
    TOTAL,                   // 전체 지출 조회
    MONTHLY,                 // 월별 조회
    TREND,                   // 소비 추이
    CATEGORY,                // 카테고리별 조회
    OVERSPENDING,            // 이상 소비 패턴 탐지
    ADVICE                   // 소비 패턴에 대한 조언 요청
}
