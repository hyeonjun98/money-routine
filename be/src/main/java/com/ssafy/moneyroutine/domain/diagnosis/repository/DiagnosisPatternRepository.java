package com.ssafy.moneyroutine.domain.diagnosis.repository;

import com.ssafy.moneyroutine.domain.diagnosis.entity.DiagnosisPattern;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiagnosisPatternRepository extends JpaRepository<DiagnosisPattern, Long> {

    List<DiagnosisPattern> findAllByDiagnosisResultId(Long diagnosisId);
}
