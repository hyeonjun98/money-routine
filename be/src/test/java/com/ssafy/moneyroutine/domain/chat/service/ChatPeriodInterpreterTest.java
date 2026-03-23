package com.ssafy.moneyroutine.domain.chat.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import com.ssafy.moneyroutine.domain.chat.entity.ChatPeriod;
import com.ssafy.moneyroutine.domain.chat.service.period.ChatPeriodInterpreter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ChatPeriodInterpreterTest {

    private final ChatPeriodInterpreter interpreter = new ChatPeriodInterpreter();
    private static final LocalDate NOW = LocalDate.of(2026, 3, 18);

    @Test
    @DisplayName("최근 N개월 해석")
    void resolve_recentMonths() {
        ChatPeriod period = interpreter.resolve("최근 2개월 소비 분석해줘", NOW);

        assertThat(period.startDate()).isEqualTo(LocalDate.of(2026, 1, 18));
        assertThat(period.endDate()).isEqualTo(LocalDate.of(2026, 3, 18));
        assertThat(period.description()).isEqualTo("최근 2개월");
    }

    @Test
    @DisplayName("최근 N주 해석")
    void resolve_recentWeeks() {
        ChatPeriod period = interpreter.resolve("최근 3주 추이 보여줘", NOW);

        assertThat(period.startDate()).isEqualTo(LocalDate.of(2026, 2, 25));
        assertThat(period.endDate()).isEqualTo(LocalDate.of(2026, 3, 18));
        assertThat(period.description()).isEqualTo("최근 3주");
    }

    @Test
    @DisplayName("최근 N일 해석")
    void resolve_recentDays() {
        ChatPeriod period = interpreter.resolve("최근 10일 내역", NOW);

        assertThat(period.startDate()).isEqualTo(LocalDate.of(2026, 3, 8));
        assertThat(period.endDate()).isEqualTo(LocalDate.of(2026, 3, 18));
        assertThat(period.description()).isEqualTo("최근 10일");
    }

    @Test
    @DisplayName("이번 달 해석")
    void resolve_thisMonth() {
        ChatPeriod period = interpreter.resolve("이번 달 총 지출", NOW);

        assertThat(period.startDate()).isEqualTo(LocalDate.of(2026, 3, 1));
        assertThat(period.endDate()).isEqualTo(LocalDate.of(2026, 3, 31));
        assertThat(period.description()).isEqualTo("이번 달");
    }

    @Test
    @DisplayName("지난 달 해석")
    void resolve_lastMonth() {
        ChatPeriod period = interpreter.resolve("지난 달 지출", NOW);

        assertThat(period.startDate()).isEqualTo(LocalDate.of(2026, 2, 1));
        assertThat(period.endDate()).isEqualTo(LocalDate.of(2026, 2, 28));
        assertThat(period.description()).isEqualTo("지난 달");
    }

    @Test
    @DisplayName("특정 월 해석 - 연도 미지정")
    void resolve_specificMonthWithoutYear() {
        ChatPeriod period = interpreter.resolve("1월 소비 알려줘", NOW);

        assertThat(period.startDate()).isEqualTo(LocalDate.of(2026, 1, 1));
        assertThat(period.endDate()).isEqualTo(LocalDate.of(2026, 1, 31));
        assertThat(period.description()).isEqualTo("2026-01");
    }

    @Test
    @DisplayName("특정 월 해석 - 연도 포함 포맷")
    void resolve_specificMonthWithYearSeparator() {
        ChatPeriod period = interpreter.resolve("2025-12 내역 분석", NOW);

        assertThat(period.startDate()).isEqualTo(LocalDate.of(2025, 12, 1));
        assertThat(period.endDate()).isEqualTo(LocalDate.of(2025, 12, 31));
        assertThat(period.description()).isEqualTo("2025-12");
    }

    @Test
    @DisplayName("복수 월 해석")
    void resolve_multipleMonths() {
        ChatPeriod period = interpreter.resolve("1월, 2월 비교해줘", NOW);

        assertThat(period.startDate()).isEqualTo(LocalDate.of(2026, 1, 1));
        assertThat(period.endDate()).isEqualTo(LocalDate.of(2026, 2, 28));
        assertThat(period.description()).isEqualTo("2026-01 ~ 2026-02");
    }

    @Test
    @DisplayName("기간 정보가 없으면 기본 최근 3개월")
    void resolve_defaultPeriod() {
        ChatPeriod period = interpreter.resolve("소비 습관 조언해줘", NOW);

        assertThat(period.startDate()).isEqualTo(LocalDate.of(2025, 12, 18));
        assertThat(period.endDate()).isEqualTo(LocalDate.of(2026, 3, 18));
        assertThat(period.description()).isEqualTo("기본 최근 3개월");
    }
}

