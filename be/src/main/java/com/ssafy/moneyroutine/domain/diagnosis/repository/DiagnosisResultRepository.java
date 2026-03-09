package com.ssafy.moneyroutine.domain.diagnosis.repository;

import com.ssafy.moneyroutine.domain.diagnosis.entity.DiagnosisResult;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiagnosisResultRepository extends JpaRepository<DiagnosisResult, Long> {

    List<DiagnosisResult> findAllByMemberIdOrderByCreatedAtDesc(Long memberId);

    Optional<DiagnosisResult> findTopByMemberIdOrderByCreatedAtDesc(Long memberId);
}
