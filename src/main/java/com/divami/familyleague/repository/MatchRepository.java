package com.divami.familyleague.repository;

import com.divami.familyleague.entity.Match;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MatchRepository extends JpaRepository<Match, Long> {

    Page<Match> findByLeagueIdAndDeletedAtIsNull(Long leagueId, Pageable pageable);

    /** First scheduled match for a league — used to compute the league prediction lock time. */
    @Query("SELECT m FROM Match m WHERE m.league.id = :leagueId AND m.deletedAt IS NULL ORDER BY m.scheduledAt ASC")
    Optional<Match> findFirstByLeagueIdOrderByScheduledAt(@Param("leagueId") Long leagueId);

    /** Matches whose prediction window should be locked right now. */
    @Query("SELECT m FROM Match m WHERE m.predictionLockAt <= :now AND m.deletedAt IS NULL AND m.status = 'SCHEDULED'")
    List<Match> findMatchesDueForLock(@Param("now") LocalDateTime now);

    /** Matches in a league that haven't started yet — for prediction window checks. */
    @Query("SELECT m FROM Match m WHERE m.league.id = :leagueId AND m.scheduledAt > :now AND m.deletedAt IS NULL")
    List<Match> findUpcomingByLeagueId(@Param("leagueId") Long leagueId, @Param("now") LocalDateTime now);
}
