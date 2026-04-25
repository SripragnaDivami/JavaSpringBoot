package com.divami.familyleague.repository;

import com.divami.familyleague.entity.Team;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TeamRepository extends JpaRepository<Team, Long> {

    /** Active teams filtered by sport with optional name search. */
    @Query("SELECT t FROM Team t WHERE t.deletedAt IS NULL AND t.sport.id = :sportId " +
           "AND (:search IS NULL OR LOWER(t.name) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Team> findBySportAndSearch(@Param("sportId") Long sportId,
                                    @Param("search") String search,
                                    Pageable pageable);

    /** All active teams with optional name search (across all sports). */
    @Query("SELECT t FROM Team t WHERE t.deletedAt IS NULL " +
           "AND (:search IS NULL OR LOWER(t.name) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Team> findAllActiveWithSearch(@Param("search") String search, Pageable pageable);
}
