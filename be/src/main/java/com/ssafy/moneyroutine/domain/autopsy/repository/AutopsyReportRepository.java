package com.ssafy.moneyroutine.domain.autopsy.repository;

import com.ssafy.moneyroutine.domain.autopsy.entity.AutopsyReport;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AutopsyReportRepository extends JpaRepository<AutopsyReport, Long> {

    List<AutopsyReport> findAllByMemberIdOrderByCreatedAtDesc(Long memberId);

    Optional<AutopsyReport> findByMemberIdAndTargetYearAndTargetMonth(
        Long memberId, Integer year, Integer month);
}
