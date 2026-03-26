package com.ssafy.moneyroutine.domain.chat.service.period;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.ssafy.moneyroutine.domain.chat.entity.ChatPeriod;
import org.springframework.stereotype.Component;

@Component
public class ChatPeriodInterpreter {

    private static final int DEFAULT_MONTHS = 3;

    private static final Pattern RECENT_PATTERN =
            Pattern.compile("최근\\s*(\\d{1,2}|한|두|세|네|다섯|여섯|일곱|여덟|아홉|열)\\s*(개월|달|주|일)");
    private static final Pattern RECENT_SPECIAL_PATTERN =
            Pattern.compile("최근\\s*(일주일|하루)");
    private static final Pattern THIS_MONTH_PATTERN =
            Pattern.compile("(이번\\s*달|당월)");
    private static final Pattern LAST_MONTH_PATTERN =
            Pattern.compile("(지난\\s*달|저번\\s*달|전월)");
    private static final Pattern MONTH_RANGE_PATTERN =
            Pattern.compile("(?:(\\d{4})\\s*년\\s*)?(\\d{1,2})\\s*(?:월)?\\s*(?:~|-|부터)\\s*(\\d{1,2})\\s*월(?:\\s*까지)?");
    private static final Pattern YEAR_MONTH_KO_PATTERN =
            Pattern.compile("(?:(\\d{4})\\s*년\\s*)?(\\d{1,2})\\s*월");
    private static final Pattern YEAR_MONTH_SEP_PATTERN =
            Pattern.compile("(\\d{4})\\s*[-./]\\s*(\\d{1,2})");

    public ChatPeriod resolve(String message) {
        return resolve(message, LocalDate.now());
    }

    public ChatPeriod resolve(String message, LocalDate now) {
        String text = message == null ? "" : message;

        ChatPeriod recentPeriod = parseRecentPeriod(text, now);
        if (recentPeriod != null) {
            return recentPeriod;
        }

        if (THIS_MONTH_PATTERN.matcher(text).find()) {
            YearMonth ym = YearMonth.from(now);
            return new ChatPeriod(ym.atDay(1), ym.atEndOfMonth(), "이번 달");
        }

        if (LAST_MONTH_PATTERN.matcher(text).find()) {
            YearMonth ym = YearMonth.from(now).minusMonths(1);
            return new ChatPeriod(ym.atDay(1), ym.atEndOfMonth(), "지난 달");
        }

        ChatPeriod monthRangePeriod = parseMonthRangePeriod(text, now);
        if (monthRangePeriod != null) {
            return monthRangePeriod;
        }

        List<MonthToken> monthTokens = extractMonthTokens(text);
        if (!monthTokens.isEmpty()) {
            return parseSpecificMonths(monthTokens, now);
        }

        return new ChatPeriod(now.minusMonths(DEFAULT_MONTHS), now, "기본 최근 3개월");
    }

    private ChatPeriod parseRecentPeriod(String text, LocalDate now) {
        Matcher matcher = RECENT_PATTERN.matcher(text);
        if (matcher.find()) {
            int amount = parseAmountToken(matcher.group(1));
            if (amount <= 0) {
                return null;
            }

            String unit = matcher.group(2);
            return switch (unit) {
                case "개월", "달" -> new ChatPeriod(
                        now.minusMonths(amount),
                        now,
                        "최근 " + amount + "개월");
                case "주" -> new ChatPeriod(
                        now.minusWeeks(amount),
                        now,
                        "최근 " + amount + "주");
                case "일" -> new ChatPeriod(
                        now.minusDays(amount),
                        now,
                        "최근 " + amount + "일");
                default -> null;
            };
        }

        Matcher specialMatcher = RECENT_SPECIAL_PATTERN.matcher(text);
        if (!specialMatcher.find()) {
            return null;
        }

        String specialUnit = specialMatcher.group(1);
        return switch (specialUnit) {
            case "일주일" -> new ChatPeriod(now.minusWeeks(1), now, "최근 1주");
            case "하루" -> new ChatPeriod(now.minusDays(1), now, "최근 1일");
            default -> null;
        };
    }

    private int parseAmountToken(String token) {
        if (token == null || token.isBlank()) {
            return -1;
        }

        try {
            return Integer.parseInt(token);
        } catch (NumberFormatException ignored) {
            return switch (token) {
                case "한" -> 1;
                case "두" -> 2;
                case "세" -> 3;
                case "네" -> 4;
                case "다섯" -> 5;
                case "여섯" -> 6;
                case "일곱" -> 7;
                case "여덟" -> 8;
                case "아홉" -> 9;
                case "열" -> 10;
                default -> -1;
            };
        }
    }

    private ChatPeriod parseSpecificMonths(List<MonthToken> monthTokens, LocalDate now) {
        List<YearMonth> resolvedMonths = monthTokens.stream()
                .map(token -> resolveYearMonth(token, now))
                .sorted(Comparator.naturalOrder())
                .toList();

        YearMonth start = resolvedMonths.get(0);
        YearMonth end = resolvedMonths.get(resolvedMonths.size() - 1);
        String description = resolvedMonths.size() == 1
                ? formatYearMonth(start)
                : formatYearMonth(start) + " ~ " + formatYearMonth(end);

        return new ChatPeriod(start.atDay(1), end.atEndOfMonth(), description);
    }

    private ChatPeriod parseMonthRangePeriod(String text, LocalDate now) {
        Matcher matcher = MONTH_RANGE_PATTERN.matcher(text);
        if (!matcher.find()) {
            return null;
        }

        Integer explicitYear = matcher.group(1) == null ? null : Integer.parseInt(matcher.group(1));
        int startMonth = Integer.parseInt(matcher.group(2));
        int endMonth = Integer.parseInt(matcher.group(3));
        if (!isValidMonth(startMonth) || !isValidMonth(endMonth)) {
            return null;
        }

        int startYear;
        int endYear;
        if (explicitYear != null) {
            startYear = explicitYear;
            endYear = startMonth <= endMonth ? explicitYear : explicitYear + 1;
        } else {
            startYear = inferYear(startMonth, now);
            endYear = inferYear(endMonth, now);

            YearMonth start = YearMonth.of(startYear, startMonth);
            YearMonth end = YearMonth.of(endYear, endMonth);
            if (start.isAfter(end)) {
                endYear = startYear + 1;
            }
        }

        YearMonth startYm = YearMonth.of(startYear, startMonth);
        YearMonth endYm = YearMonth.of(endYear, endMonth);
        String description = formatYearMonth(startYm) + " ~ " + formatYearMonth(endYm);
        return new ChatPeriod(startYm.atDay(1), endYm.atEndOfMonth(), description);
    }

    private YearMonth resolveYearMonth(MonthToken token, LocalDate now) {
        int year = token.year != null
                ? token.year
                : inferYear(token.month, now);
        return YearMonth.of(year, token.month);
    }

    private int inferYear(int month, LocalDate now) {
        int currentYear = now.getYear();
        return month > now.getMonthValue() ? currentYear - 1 : currentYear;
    }

    private List<MonthToken> extractMonthTokens(String text) {
        List<MonthToken> tokens = new ArrayList<>();

        Matcher sepMatcher = YEAR_MONTH_SEP_PATTERN.matcher(text);
        while (sepMatcher.find()) {
            int year = Integer.parseInt(sepMatcher.group(1));
            int month = Integer.parseInt(sepMatcher.group(2));
            if (isValidMonth(month)) {
                tokens.add(new MonthToken(year, month, sepMatcher.start()));
            }
        }

        Matcher koMatcher = YEAR_MONTH_KO_PATTERN.matcher(text);
        while (koMatcher.find()) {
            String yearText = koMatcher.group(1);
            Integer year = yearText == null ? null : Integer.parseInt(yearText);
            int month = Integer.parseInt(koMatcher.group(2));
            if (isValidMonth(month)) {
                tokens.add(new MonthToken(year, month, koMatcher.start()));
            }
        }

        tokens.sort(Comparator.comparingInt(MonthToken::index));
        return tokens;
    }

    private boolean isValidMonth(int month) {
        return month >= 1 && month <= 12;
    }

    private String formatYearMonth(YearMonth ym) {
        return String.format("%04d-%02d", ym.getYear(), ym.getMonthValue());
    }

    private record MonthToken(
            Integer year,
            int month,
            int index
    ) {
    }
}

