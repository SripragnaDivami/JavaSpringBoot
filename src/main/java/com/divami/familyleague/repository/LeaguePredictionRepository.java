package com.divami.familyleague.repository;

import com.divami.familyleague.entity.LeaguePrediction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LeaguePredictionRepository extends JpaRepository<LeaguePrediction, Long> {

    Optional<LeaguePrediction> findByLeagueIdAndUserId(Long leagueId, Long userId);

    /** All league predictions — only visible after the prediction lock. */
    Page<LeaguePrediction> findByLeagueId(Long leagueId, Pageable pageable);
}
