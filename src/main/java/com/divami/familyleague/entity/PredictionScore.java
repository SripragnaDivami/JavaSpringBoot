package com.divami.familyleague.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * System-calculated score for a single match prediction.
 * Written exclusively by the async scoring job triggered after admin publishes a result.
 * Never created or modified via any API endpoint — not even by admin.
 *
 * Each of the three prediction dimensions (winner, toss, POTM) contributes 0 or 1 point.
 * Maximum per-match score is 3 points.
 * Tie matches: both teams are treated as winners so any user who predicted either team
 * gets 1 winner point.
 */
@Entity
@Table(name = "prediction_score")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PredictionScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_prediction_id", nullable = false, unique = true)
    private MatchPrediction matchPrediction;

    /** Denormalised for efficient leaderboard queries without joining through match_prediction. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", nullable = false)
    private Match match;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** 1 if predicted winner matched actual winner (or tie), else 0. */
    @Column(name = "winner_points", nullable = false)
    @Builder.Default
    private Integer winnerPoints = 0;

    /** 1 if predicted toss winner matched actual, else 0. */
    @Column(name = "toss_points", nullable = false)
    @Builder.Default
    private Integer tossPoints = 0;

    /** 1 if predicted POTM matched actual, else 0. */
    @Column(name = "potm_points", nullable = false)
    @Builder.Default
    private Integer potmPoints = 0;

    /** Pre-computed sum of the three dimensions (0–3). */
    @Column(name = "total_points", nullable = false)
    @Builder.Default
    private Integer totalPoints = 0;

    /** Timestamp when the async scoring job populated this row. */
    @Column(name = "calculated_at")
    private LocalDateTime calculatedAt;
}
