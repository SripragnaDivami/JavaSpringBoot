package com.divami.familyleague.entity;

import com.divami.familyleague.entity.enums.LeagueStatus;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * One row represents a single league season (e.g. "IPL 2024").
 *
 * Status transitions: UPCOMING → ACTIVE → CLOSED.
 * Once CLOSED the league is permanently read-only for all personas including admin.
 * {@code totalTeams} drives the size of the standings/prediction arrays (1..n ranks).
 */
@Entity
@Table(name = "league")
@EntityListeners(AuditingEntityListener.class)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class League {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sport_id", nullable = false)
    private Sport sport;

    /** Display name of the league e.g. "IPL". */
    @Column(nullable = false, length = 150)
    private String name;

    /** Season identifier e.g. "2024". Combined with name it uniquely describes the instance. */
    @Column(nullable = false, length = 20)
    private String season;

    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * Current lifecycle state.
     * UPCOMING — no match has been played yet.
     * ACTIVE   — first match started; results may still be pending.
     * CLOSED   — admin finalised; strictly read-only.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private LeagueStatus status = LeagueStatus.UPCOMING;

    /** Number of participating teams; determines the n in "rank 1 to n" predictions. */
    @Column(name = "total_teams", nullable = false)
    private Integer totalTeams;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /** Admin who created this league season. */
    @Column(name = "created_by", updatable = false)
    private Long createdBy;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}
