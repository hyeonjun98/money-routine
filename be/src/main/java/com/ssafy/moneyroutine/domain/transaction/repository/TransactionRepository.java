package com.ssafy.moneyroutine.domain.transaction.repository;

import com.ssafy.moneyroutine.domain.transaction.entity.Transaction;
import com.ssafy.moneyroutine.domain.transaction.entity.SourceType;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    boolean existsByMemberIdAndTransactionUniqueNo(Long memberId, String transactionUniqueNo);

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query(
        "DELETE FROM Transaction t WHERE t.member.id = :memberId AND t.transactionUniqueNo LIKE 'seed-%'"
    )
    int deleteAllSeedTransactionsByMemberId(@Param("memberId") Long memberId);

    List<Transaction> findAllByMemberIdAndTransactionDateBetweenOrderByTransactionDateDescTransactionTimeDesc(
        Long memberId, LocalDate startDate, LocalDate endDate);

    List<Transaction> findAllByMemberIdAndSourceTypeAndTransactionDateBetweenOrderByTransactionDateDescTransactionTimeDesc(
        Long memberId, SourceType sourceType, LocalDate startDate, LocalDate endDate);

    @Query("SELECT t FROM Transaction t WHERE t.member.id = :memberId " +
           "AND EXTRACT(YEAR FROM t.transactionDate) = :year " +
           "AND EXTRACT(MONTH FROM t.transactionDate) = :month " +
           "ORDER BY t.transactionDate DESC, t.transactionTime DESC")
    List<Transaction> findByMemberIdAndYearMonth(
        @Param("memberId") Long memberId,
        @Param("year") int year,
        @Param("month") int month);

    @Query("SELECT t FROM Transaction t WHERE t.member.id = :memberId " +
           "AND EXTRACT(YEAR FROM t.transactionDate) = :year " +
           "AND EXTRACT(MONTH FROM t.transactionDate) = :month " +
           "AND (:categoryId IS NULL OR t.categoryId = :categoryId) " +
           "ORDER BY t.transactionDate DESC, t.transactionTime DESC")
    Page<Transaction> findByMemberIdAndYearMonthAndCategory(
        @Param("memberId") Long memberId,
        @Param("year") int year,
        @Param("month") int month,
        @Param("categoryId") String categoryId,
        Pageable pageable);

    // 월별 합계 조회 (trends용)
    @Query("SELECT EXTRACT(YEAR FROM t.transactionDate), EXTRACT(MONTH FROM t.transactionDate), " +
           "SUM(t.amount), COUNT(t) " +
           "FROM Transaction t " +
           "WHERE t.member.id = :memberId " +
           "AND t.transactionDate >= :startDate " +
           "AND t.transactionDate <= :endDate " +
           "GROUP BY EXTRACT(YEAR FROM t.transactionDate), EXTRACT(MONTH FROM t.transactionDate) " +
           "ORDER BY EXTRACT(YEAR FROM t.transactionDate) ASC, EXTRACT(MONTH FROM t.transactionDate) ASC")
    List<Object[]> findMonthlyTotals(
        @Param("memberId") Long memberId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate);

    // 일별 합계 조회 (calendar용)
    @Query("SELECT t.transactionDate, SUM(t.amount), COUNT(t) " +
           "FROM Transaction t " +
           "WHERE t.member.id = :memberId " +
           "AND EXTRACT(YEAR FROM t.transactionDate) = :year " +
           "AND EXTRACT(MONTH FROM t.transactionDate) = :month " +
           "GROUP BY t.transactionDate " +
           "ORDER BY t.transactionDate ASC")
    List<Object[]> findDailyTotals(
        @Param("memberId") Long memberId,
        @Param("year") int year,
        @Param("month") int month);

    // 시간대별 합계 조회
    @Query("SELECT EXTRACT(HOUR FROM t.transactionTime), SUM(t.amount), COUNT(t) " +
           "FROM Transaction t " +
           "WHERE t.member.id = :memberId " +
           "AND EXTRACT(YEAR FROM t.transactionDate) = :year " +
           "AND EXTRACT(MONTH FROM t.transactionDate) = :month " +
           "AND t.transactionTime IS NOT NULL " +
           "GROUP BY EXTRACT(HOUR FROM t.transactionTime) " +
           "ORDER BY EXTRACT(HOUR FROM t.transactionTime) ASC")
    List<Object[]> findHourlyTotals(
        @Param("memberId") Long memberId,
        @Param("year") int year,
        @Param("month") int month);
}
