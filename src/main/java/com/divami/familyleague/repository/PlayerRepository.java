package com.divami.familyleague.repository;

import com.divami.familyleague.entity.Player;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerRepository extends JpaRepository<Player, Long> {

    Page<Player> findByTeamIdAndDeletedAtIsNull(Long teamId, Pageable pageable);
}
