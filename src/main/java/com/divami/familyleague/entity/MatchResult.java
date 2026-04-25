package com.divami.familyleague.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Official result for a completed match, entered manually by admin.
 * Kept in a separate table so admin can correct results without touching the match schedule.
 * Publishing this record triggers the async scoring job that recalculates
 * {@link PredictionScore} and {@link Leaderboard} entries.
 *
 * {@code isTie = true} means the match ended in a draw; both sides count as winners
 * for prediction scoring purposes (each matching prediction earns 1 point).
 */
@Entity
@Table(name = "match_result")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MatchResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** One-to-one with match; a match can only have one official result row. */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", nullable = false, unique = true)
    private Match match;

    /** Null when the match is a tie (see {@code isTie}). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "winning_team_id")
    private Team winningTeam;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "toss_winner_team_id")
    private Team tossWinnerTeam;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_of_match_id")
    private Player playerOfMatch;

    /** When true both teams count as having won for prediction scoring. */
    @Column(name = "is_tie", nullable = false)
    @Builder.Default
    private Boolean isTie = false;

    @Column(name = "result_notes", columnDefinition = "TEXT")
    private String resultNotes;

    /** Timestamp when the admin first published this result. */
    @Column(name = "result_declared_at")
    private LocalDateTime resultDeclaredAt;

    /** Admin who submitted this result. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "declared_by")
    private User declaredBy;

    /** Admin sets this to true after reviewing the result for correctness. */
    @Column(name = "is_verified", nullable = false)
    @Builder.Default
    private Boolean isVerified = false;
}
