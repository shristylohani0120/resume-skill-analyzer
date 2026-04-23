package com.resumeiq.analyzer.repository;

import com.resumeiq.analyzer.model.AnalysisResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AnalysisResultRepository extends JpaRepository<AnalysisResult, Long> {
    List<AnalysisResult> findByResumeIdOrderByAnalyzedAtDesc(Long resumeId);
}