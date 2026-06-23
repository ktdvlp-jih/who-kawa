package com.whokawa.analysis.repository;

import com.whokawa.analysis.entity.AnalysisSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnalysisSessionRepository extends JpaRepository<AnalysisSession, Long> {

    Page<AnalysisSession> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
