package com.ssafy.moneyroutine.domain.chat.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.ssafy.moneyroutine.domain.chat.entity.ChatPeriod;
import com.ssafy.moneyroutine.domain.chat.service.period.ChatPeriodInterpreter;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ChatPeriodInterpreterRangeTest {

    private final ChatPeriodInterpreter interpreter = new ChatPeriodInterpreter();

    @Test
    @DisplayName("parses shorthand month range like 1~3월 as inclusive range")
    void resolve_parsesShorthandMonthRange() {
        ChatPeriod period = interpreter.resolve("1~3월 소비 추이 보여줘", LocalDate.of(2026, 3, 26));

        assertThat(period.startDate()).isEqualTo(LocalDate.of(2026, 1, 1));
        assertThat(period.endDate()).isEqualTo(LocalDate.of(2026, 3, 31));
        assertThat(period.description()).isEqualTo("2026-01 ~ 2026-03");
    }

    @Test
    @DisplayName("parses explicit month range like 1월부터 3월까지 as inclusive range")
    void resolve_parsesExplicitMonthRange() {
        ChatPeriod period = interpreter.resolve("올해 1월부터 3월까지 카테고리 분석", LocalDate.of(2026, 3, 26));

        assertThat(period.startDate()).isEqualTo(LocalDate.of(2026, 1, 1));
        assertThat(period.endDate()).isEqualTo(LocalDate.of(2026, 3, 31));
        assertThat(period.description()).isEqualTo("2026-01 ~ 2026-03");
    }

    @Test
    @DisplayName("parses natural korean recent expression like 최근 한 달")
    void resolve_parsesNaturalRecentOneMonth() {
        ChatPeriod period = interpreter.resolve("최근 한 달 소비 습관 조언해줘", LocalDate.of(2026, 3, 26));

        assertThat(period.startDate()).isEqualTo(LocalDate.of(2026, 2, 26));
        assertThat(period.endDate()).isEqualTo(LocalDate.of(2026, 3, 26));
        assertThat(period.description()).isEqualTo("최근 1개월");
    }
}
