package com.divami.familyleague.repository;

import com.divami.familyleague.entity.Leaderboard;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LeaderboardRepository extends JpaRepository<Leaderboard, Long> {

    /** Full leaderboard ordered by rank for display. */
    Page<Leaderboard> findByLeagueIdOrderByRankAsc(Long leagueId, Pageable pageable);

    Optional<Leaderboard> findByLeagueIdAndUserId(Long leagueId, Long userId);

    /** All entries for a league — used by the async job to recalculate ranks. */
    @Query("SELECT lb FROM Leaderboard lb WHERE lb.league.id = :leagueId ORDER BY lb.totalPoints DESC")
    List<Leaderboard> findByLeagueIdOrderByTotalPointsDesc(@Param("leagueId") Long leagueId);
}
