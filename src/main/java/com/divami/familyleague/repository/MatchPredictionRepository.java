package com.divami.familyleague.repository;

import com.divami.familyleague.entity.MatchPrediction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MatchPredictionRepository extends JpaRepository<MatchPrediction, Long> {

    Optional<MatchPrediction> findByMatchIdAndUserId(Long matchId, Long userId);

    /** All predictions for a match — only exposed after the prediction lock. */
    Page<MatchPrediction> findByMatchId(Long matchId, Pageable pageable);

    /** All unlocked predictions for a match (used by the lock job). */
    List<MatchPrediction> findByMatchIdAndIsLockedFalse(Long matchId);

    /** Batch-lock all predictions for a match once predictionLockAt passes. */
    @Modifying
    @Query("UPDATE MatchPrediction mp SET mp.isLocked = true WHERE mp.match.id = :matchId AND mp.isLocked = false")
    int lockAllForMatch(@Param("matchId") Long matchId);
}
