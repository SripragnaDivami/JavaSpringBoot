package com.divami.familyleague.repository;

import com.divami.familyleague.entity.LeagueMember;
import com.divami.familyleague.entity.enums.MemberStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LeagueMemberRepository extends JpaRepository<LeagueMember, Long> {

    Optional<LeagueMember> findByLeagueIdAndUserId(Long leagueId, Long userId);

    boolean existsByLeagueIdAndUserId(Long leagueId, Long userId);

    /** All leagues a specific user has joined (for /api/my-leagues). */
    Page<LeagueMember> findByUserIdAndStatus(Long userId, MemberStatus status, Pageable pageable);

    List<LeagueMember> findByLeagueIdAndStatus(Long leagueId, MemberStatus status);
}
