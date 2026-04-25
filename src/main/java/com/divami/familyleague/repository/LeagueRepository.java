package com.divami.familyleague.repository;

import com.divami.familyleague.entity.League;
import com.divami.familyleague.entity.enums.LeagueStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LeagueRepository extends JpaRepository<League, Long> {

    /** Active leagues visible to users with optional name search and status filter. */
    @Query("SELECT l FROM League l WHERE l.deletedAt IS NULL " +
           "AND (:status IS NULL OR l.status = :status) " +
           "AND (:search IS NULL OR LOWER(l.name) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<League> findAllWithFilters(@Param("status") LeagueStatus status,
                                    @Param("search") String search,
                                    Pageable pageable);
}
