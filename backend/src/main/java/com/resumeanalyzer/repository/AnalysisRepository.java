package com.resumeanalyzer.repository;

import com.resumeanalyzer.entity.Analysis;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface AnalysisRepository extends JpaRepository<Analysis, Long> {

    List<Analysis> findByResumeUserIdOrderByCreatedAtDesc(Long userId);

    List<Analysis> findByResumeIdOrderByCreatedAtDesc(Long resumeId);

    @Query("SELECT COUNT(a) FROM Analysis a WHERE a.resume.user.id = :userId")
    long countByUserId(Long userId);

    @Query("SELECT AVG(a.atsScore) FROM Analysis a WHERE a.resume.user.id = :userId")
    Optional<Double> avgAtsScoreByUserId(Long userId);

    @Query("SELECT a FROM Analysis a WHERE a.resume.user.id = :userId ORDER BY a.createdAt DESC")
    List<Analysis> findRecentByUserId(Long userId, Pageable pageable);
}
