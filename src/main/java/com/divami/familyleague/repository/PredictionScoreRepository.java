package com.divami.familyleague.repository;

import com.divami.familyleague.entity.PredictionScore;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PredictionScoreRepository extends JpaRepository<PredictionScore, Long> {

    /** Score breakdown per user for one match — shown on match score pages. */
    Page<PredictionScore> findByMatchId(Long matchId, Pageable pageable);

    /** All scores for a user across all matches in a league — feeds leaderboard recalculation. */
    @Query("SELECT ps FROM PredictionScore ps WHERE ps.user.id = :userId AND ps.match.league.id = :leagueId")
    List<PredictionScore> findByUserIdAndLeagueId(@Param("userId") Long userId,
                                                   @Param("leagueId") Long leagueId);

    /** Sum of total_points for a user in a league — used by leaderboard aggregation. */
    @Query("SELECT COALESCE(SUM(ps.totalPoints), 0) FROM PredictionScore ps WHERE ps.user.id = :userId AND ps.match.league.id = :leagueId")
    Integer sumTotalPointsByUserIdAndLeagueId(@Param("userId") Long userId,
                                               @Param("leagueId") Long leagueId);

    /** All scores for admin to view per league (GET /api/admin/leagues/{id}/scores). */
    @Query("SELECT ps FROM PredictionScore ps WHERE ps.match.league.id = :leagueId")
    Page<PredictionScore> findByLeagueId(@Param("leagueId") Long leagueId, Pageable pageable);
}
