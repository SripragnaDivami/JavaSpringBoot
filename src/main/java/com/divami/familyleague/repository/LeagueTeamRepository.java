package com.divami.familyleague.repository;

import com.divami.familyleague.entity.LeagueTeam;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LeagueTeamRepository extends JpaRepository<LeagueTeam, Long> {

    List<LeagueTeam> findByLeagueId(Long leagueId);

    Optional<LeagueTeam> findByLeagueIdAndTeamId(Long leagueId, Long teamId);

    boolean existsByLeagueIdAndTeamId(Long leagueId, Long teamId);

    int countByLeagueId(Long leagueId);
}
