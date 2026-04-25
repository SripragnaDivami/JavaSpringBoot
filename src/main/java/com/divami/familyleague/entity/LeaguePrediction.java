package com.divami.familyleague.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * A user's prediction of the full final standings for an entire league season.
 * The user ranks all participating teams from position 1 (champion) to n (last place).
 * Individual ranked team positions are stored in {@link LeaguePredictionRank}.
 *
 * {@code lockAt} is computed as (first match scheduledAt - 4 hours) when the league's
 * first match is created. {@code isLocked} is flipped by the scheduled lock job.
 */
@Entity
@Table(name = "league_prediction",
       uniqueConstraints = @UniqueConstraint(columnNames = {"league_id", "user_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LeaguePrediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "league_id", nullable = false)
    private League league;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** True after the 4-hour cutoff before the first match. No further edits allowed. */
    @Column(name = "is_locked", nullable = false)
    @Builder.Default
    private Boolean isLocked = false;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /** Cutoff computed from the first match's scheduledAt - 4 hours. */
    @Column(name = "lock_at")
    private LocalDateTime lockAt;

    /** Ordered list of team rank entries for this prediction. */
    @OneToMany(mappedBy = "leaguePrediction", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<LeaguePredictionRank> ranks = new ArrayList<>();
}
