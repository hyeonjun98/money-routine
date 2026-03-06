package com.ssafy.moneyroutine.domain.dashboard.service;

import com.ssafy.moneyroutine.domain.category.entity.Category;
import com.ssafy.moneyroutine.domain.category.repository.CategoryRepository;
import com.ssafy.moneyroutine.domain.dashboard.dto.response.CategorySummaryDto;
import com.ssafy.moneyroutine.domain.dashboard.dto.response.DailySpendingDto;
import com.ssafy.moneyroutine.domain.dashboard.dto.response.DashboardDailyResponseDto;
import com.ssafy.moneyroutine.domain.dashboard.dto.response.DashboardHourlyResponseDto;
import com.ssafy.moneyroutine.domain.dashboard.dto.response.DashboardSummaryResponseDto;
import com.ssafy.moneyroutine.domain.dashboard.dto.response.DashboardTransactionResponseDto;
import com.ssafy.moneyroutine.domain.dashboard.dto.response.DashboardTrendsResponseDto;
import com.ssafy.moneyroutine.domain.dashboard.dto.response.HourlySpendingDto;
import com.ssafy.moneyroutine.domain.dashboard.dto.response.MonthlyTrendDto;
import com.ssafy.moneyroutine.domain.dashboard.dto.response.PaginationDto;
import com.ssafy.moneyroutine.domain.dashboard.dto.response.TransactionItemDto;
import com.ssafy.moneyroutine.domain.transaction.entity.Transaction;
import com.ssafy.moneyroutine.domain.transaction.repository.TransactionRepository;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardService {

    private static final DateTimeFormatter YEAR_MONTH_FMT = DateTimeFormatter.ofPattern("yyyy-MM");

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public DashboardSummaryResponseDto getSummary(Long memberId, String monthStr) {
        YearMonth ym = YearMonth.parse(monthStr, YEAR_MONTH_FMT);
        YearMonth prevYm = ym.minusMonths(1);

        log.debug("대시보드 요약 조회: memberId={}, month={}", memberId, monthStr);

        List<Transaction> currentTxs = transactionRepository.findByMemberIdAndYearMonth(
                memberId, ym.getYear(), ym.getMonthValue());
        List<Transaction> prevTxs = transactionRepository.findByMemberIdAndYearMonth(
                memberId, prevYm.getYear(), prevYm.getMonthValue());

        long totalSpent = currentTxs.stream().mapToLong(Transaction::getAmount).sum();
        long prevMonthSpent = prevTxs.stream().mapToLong(Transaction::getAmount).sum();
        double changePercent = prevMonthSpent == 0 ? 0.0
                : Math.round(((double)(totalSpent - prevMonthSpent) / prevMonthSpent) * 1000.0) / 10.0;

        // 카테고리별 집계 (현재 월)
        Map<String, Long> categoryAmounts = new LinkedHashMap<>();
        Map<String, Long> categoryCounts = new LinkedHashMap<>();
        for (Transaction t : currentTxs) {
            String catId = t.getCategoryId() != null ? t.getCategoryId() : "NONE";
            categoryAmounts.merge(catId, t.getAmount(), Long::sum);
            categoryCounts.merge(catId, 1L, Long::sum);
        }

        // 카테고리별 집계 (전월)
        Map<String, Long> prevCategoryAmounts = new LinkedHashMap<>();
        for (Transaction t : prevTxs) {
            String catId = t.getCategoryId() != null ? t.getCategoryId() : "NONE";
            prevCategoryAmounts.merge(catId, t.getAmount(), Long::sum);
        }

        // 카테고리명 조회 캐시
        Map<String, String> categoryNameCache = new LinkedHashMap<>();
        for (String catId : categoryAmounts.keySet()) {
            String name = categoryRepository.findByCategoryId(catId)
                    .map(Category::getCategoryName)
                    .orElse("기타");
            categoryNameCache.put(catId, name);
        }

        List<CategorySummaryDto> categorySummary = categoryAmounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .map(entry -> {
                    String catId = entry.getKey();
                    long amount = entry.getValue();
                    long prevAmount = prevCategoryAmounts.getOrDefault(catId, 0L);
                    double pct = totalSpent == 0 ? 0.0
                            : Math.round((double) amount / totalSpent * 1000.0) / 10.0;
                    double catChange = prevAmount == 0 ? 0.0
                            : Math.round(((double)(amount - prevAmount) / prevAmount) * 1000.0) / 10.0;

                    return CategorySummaryDto.builder()
                            .categoryId(catId)
                            .categoryName(categoryNameCache.get(catId))
                            .amount(amount)
                            .count(categoryCounts.get(catId))
                            .percent(pct)
                            .prevMonthAmount(prevAmount)
                            .changePercent(catChange)
                            .build();
                })
                .collect(Collectors.toList());

        CategorySummaryDto topCategory = categorySummary.isEmpty() ? null : categorySummary.get(0);

        return DashboardSummaryResponseDto.builder()
                .month(monthStr)
                .totalSpent(totalSpent)
                .prevMonthSpent(prevMonthSpent)
                .changePercent(changePercent)
                .transactionCount((long) currentTxs.size())
                .topCategory(topCategory)
                .categorySummary(categorySummary)
                .build();
    }

    @Transactional(readOnly = true)
    public DashboardTransactionResponseDto getTransactions(Long memberId, String monthStr,
                                                           String categoryId, int page, int size) {
        YearMonth ym = YearMonth.parse(monthStr, YEAR_MONTH_FMT);
        String catId = (categoryId == null || categoryId.isBlank() || "all".equalsIgnoreCase(categoryId))
                ? null : categoryId;

        log.debug("대시보드 거래내역 조회: memberId={}, month={}, category={}", memberId, monthStr, catId);

        Page<Transaction> txPage = transactionRepository.findByMemberIdAndYearMonthAndCategory(
                memberId, ym.getYear(), ym.getMonthValue(), catId,
                PageRequest.of(page - 1, size));

        List<TransactionItemDto> items = txPage.getContent().stream()
                .map(TransactionItemDto::from)
                .collect(Collectors.toList());

        PaginationDto pagination = PaginationDto.builder()
                .page(page)
                .size(size)
                .totalElements(txPage.getTotalElements())
                .totalPages(txPage.getTotalPages())
                .build();

        return DashboardTransactionResponseDto.builder()
                .transactions(items)
                .pagination(pagination)
                .build();
    }

    @Transactional(readOnly = true)
    public DashboardTrendsResponseDto getTrends(Long memberId, int months) {
        log.debug("대시보드 추이 조회: memberId={}, months={}", memberId, months);

        LocalDate endDate = LocalDate.now().withDayOfMonth(1).minusDays(1);
        LocalDate startDate = LocalDate.now().withDayOfMonth(1).minusMonths(months - 1L);

        List<Object[]> rows = transactionRepository.findMonthlyTotals(memberId, startDate, endDate);

        // 쿼리 결과를 월→데이터 맵으로
        Map<String, Object[]> resultMap = new LinkedHashMap<>();
        for (Object[] row : rows) {
            int year = ((Number) row[0]).intValue();
            int month = ((Number) row[1]).intValue();
            String key = String.format("%d-%02d", year, month);
            resultMap.put(key, row);
        }

        // months 개월치 모두 채우기 (데이터 없는 월은 0으로)
        List<MonthlyTrendDto> trends = new ArrayList<>();
        YearMonth cursor = YearMonth.now().minusMonths(months - 1L);
        YearMonth current = YearMonth.now();

        while (!cursor.isAfter(current)) {
            String key = cursor.format(YEAR_MONTH_FMT);
            Object[] row = resultMap.get(key);
            long totalSpent = row != null ? ((Number) row[2]).longValue() : 0L;
            long count = row != null ? ((Number) row[3]).longValue() : 0L;

            trends.add(MonthlyTrendDto.builder()
                    .month(key)
                    .totalSpent(totalSpent)
                    .transactionCount(count)
                    .build());

            cursor = cursor.plusMonths(1);
        }

        return DashboardTrendsResponseDto.builder()
                .trends(trends)
                .build();
    }

    @Transactional(readOnly = true)
    public DashboardDailyResponseDto getDaily(Long memberId, String monthStr) {
        YearMonth ym = YearMonth.parse(monthStr, YEAR_MONTH_FMT);
        log.debug("대시보드 일별 조회: memberId={}, month={}", memberId, monthStr);

        List<Object[]> rows = transactionRepository.findDailyTotals(
                memberId, ym.getYear(), ym.getMonthValue());

        List<DailySpendingDto> daily = rows.stream()
                .map(row -> DailySpendingDto.builder()
                        .date((LocalDate) row[0])
                        .totalSpent(((Number) row[1]).longValue())
                        .transactionCount(((Number) row[2]).longValue())
                        .build())
                .sorted(Comparator.comparing(DailySpendingDto::getDate))
                .collect(Collectors.toList());

        return DashboardDailyResponseDto.builder()
                .daily(daily)
                .build();
    }

    @Transactional(readOnly = true)
    public DashboardHourlyResponseDto getHourly(Long memberId, String monthStr) {
        YearMonth ym = YearMonth.parse(monthStr, YEAR_MONTH_FMT);
        log.debug("대시보드 시간대별 조회: memberId={}, month={}", memberId, monthStr);

        List<Object[]> rows = transactionRepository.findHourlyTotals(
                memberId, ym.getYear(), ym.getMonthValue());

        // 쿼리 결과를 hour→데이터 맵으로
        Map<Integer, Object[]> resultMap = new LinkedHashMap<>();
        for (Object[] row : rows) {
            resultMap.put(((Number) row[0]).intValue(), row);
        }

        // 0~23시 모두 채우기
        List<HourlySpendingDto> hourly = new ArrayList<>();
        for (int h = 0; h < 24; h++) {
            Object[] row = resultMap.get(h);
            hourly.add(HourlySpendingDto.builder()
                    .hour(h)
                    .amount(row != null ? ((Number) row[1]).longValue() : 0L)
                    .count(row != null ? ((Number) row[2]).longValue() : 0L)
                    .build());
        }

        return DashboardHourlyResponseDto.builder()
                .hourly(hourly)
                .build();
    }
}
