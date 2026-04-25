package com.divami.familyleague.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Real-world team standings in a league, updated by admin after each match result.
 * These standings are used at league close to score each user's league-level prediction
 * by comparing predicted positions against the actual finishing positions stored here.
 *
 * Note: {@code points} here refers to actual league competition points (wins × 2, tie × 1),
 * not prediction points. Prediction scores are in {@link PredictionScore} and {@link Leaderboard}.
 */
@Entity
@Table(name = "league_standing",
       uniqueConstraints = @UniqueConstraint(columnNames = {"league_id", "team_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LeagueStanding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "league_id", nullable = false)
    private League league;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    /** Current league table rank (1 = top). */
    @Column(nullable = false)
    private Integer position;

    /** Real competition points (not prediction points). */
    @Column(nullable = false)
    @Builder.Default
    private Integer points = 0;

    @Column(name = "matches_played", nullable = false)
    @Builder.Default
    private Integer matchesPlayed = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer wins = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer losses = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer ties = 0;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
