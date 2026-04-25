package com.divami.familyleague.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * A user's prediction for a single match covering winner, toss, and player of the match.
 * One row per user per match — enforced by a unique constraint.
 *
 * {@code isLocked = true} is set by the scheduled lock job when the system clock passes
 * {@link Match#getPredictionLockAt()}. Once locked the record is immutable; the service
 * rejects any PUT request for a locked prediction.
 * After the prediction window closes all users' predictions become visible to each other.
 */
@Entity
@Table(name = "match_prediction",
       uniqueConstraints = @UniqueConstraint(columnNames = {"match_id", "user_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MatchPrediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", nullable = false)
    private Match match;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** User's predicted match winner. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "predicted_winner_id")
    private Team predictedWinner;

    /** User's predicted toss winner. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "predicted_toss_winner_id")
    private Team predictedTossWinner;

    /** User's predicted player of the match. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "predicted_player_of_match_id")
    private Player predictedPlayerOfMatch;

    /** When the user first submitted predictions for this match. */
    @Column(name = "submitted_at", updatable = false)
    private LocalDateTime submittedAt;

    /** Tracks the most recent edit before the lock time. */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * True after the system lock job runs at predictionLockAt.
     * Any write attempt against a locked prediction is rejected at the service layer.
     */
    @Column(name = "is_locked", nullable = false)
    @Builder.Default
    private Boolean isLocked = false;
}
