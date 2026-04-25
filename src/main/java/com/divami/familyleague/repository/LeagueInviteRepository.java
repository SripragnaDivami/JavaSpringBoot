package com.divami.familyleague.repository;

import com.divami.familyleague.entity.LeagueInvite;
import com.divami.familyleague.entity.enums.InviteStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LeagueInviteRepository extends JpaRepository<LeagueInvite, Long> {

    /** Pending invites for a specific user (shown on /api/invites). */
    Page<LeagueInvite> findByInvitedUserIdAndStatus(Long userId, InviteStatus status, Pageable pageable);

    Optional<LeagueInvite> findByLeagueIdAndInvitedUserId(Long leagueId, Long userId);

    boolean existsByLeagueIdAndInvitedUserIdAndStatus(Long leagueId, Long userId, InviteStatus status);
}
