package com.divami.familyleague.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Aggregated prediction score and rank for a user within a league.
 * Recalculated asynchronously after every confirmed match result.
 * This is the definitive source of truth for rankings shown to all users.
 *
 * {@code totalPoints} = sum of all {@link PredictionScore#getTotalPoints()} for this user
 * within this league. The async job also sends an email to admin when recalculation completes.
 */
@Entity
@Table(name = "leaderboard",
       uniqueConstraints = @UniqueConstraint(columnNames = {"league_id", "user_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Leaderboard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "league_id", nullable = false)
    private League league;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "total_points", nullable = false)
    @Builder.Default
    private Integer totalPoints = 0;

    /** Rank within the league; 1 = highest scorer. Recalculated by the async job. */
    @Column(nullable = false)
    @Builder.Default
    private Integer rank = 0;

    /** How many matches in this league this user submitted a prediction for. */
    @Column(name = "matches_predicted", nullable = false)
    @Builder.Default
    private Integer matchesPredicted = 0;

    @Column(name = "last_updated_at")
    private LocalDateTime lastUpdatedAt;
}
