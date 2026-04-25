package com.divami.familyleague.repository;

import com.divami.familyleague.entity.LeagueStanding;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LeagueStandingRepository extends JpaRepository<LeagueStanding, Long> {

    /** Full standings table for a league ordered by position. */
    List<LeagueStanding> findByLeagueIdOrderByPosition(Long leagueId);

    Optional<LeagueStanding> findByLeagueIdAndTeamId(Long leagueId, Long teamId);
}
