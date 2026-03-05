package com.ssafy.moneyroutine.domain.transaction.repository;

import com.ssafy.moneyroutine.domain.transaction.entity.Transaction;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    boolean existsByMemberIdAndTransactionUniqueNo(Long memberId, String transactionUniqueNo);

    List<Transaction> findAllByMemberIdAndTransactionDateBetweenOrderByTransactionDateDescTransactionTimeDesc(
        Long memberId, LocalDate startDate, LocalDate endDate);

    @Query("SELECT t FROM Transaction t WHERE t.member.id = :memberId " +
           "AND FUNCTION('YEAR', t.transactionDate) = :year " +
           "AND FUNCTION('MONTH', t.transactionDate) = :month " +
           "ORDER BY t.transactionDate DESC, t.transactionTime DESC")
    List<Transaction> findByMemberIdAndYearMonth(
        @Param("memberId") Long memberId,
        @Param("year") int year,
        @Param("month") int month);
}
