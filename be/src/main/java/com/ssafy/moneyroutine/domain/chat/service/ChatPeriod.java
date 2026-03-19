package com.ssafy.moneyroutine.domain.chat.service;

import java.time.LocalDate;
import java.util.Objects;

public record ChatPeriod(
        LocalDate startDate,
        LocalDate endDate,
        String description
) {
    public ChatPeriod {
        Objects.requireNonNull(startDate, "startDate must not be null");
        Objects.requireNonNull(endDate, "endDate must not be null");
        Objects.requireNonNull(description, "description must not be null");
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("startDate must be before or equal to endDate");
        }
    }
}

