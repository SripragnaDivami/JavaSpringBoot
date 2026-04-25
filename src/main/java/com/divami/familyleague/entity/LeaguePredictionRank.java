package com.divami.familyleague.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * A single team's predicted position within a user's league prediction.
 * One row per team per league prediction; together they form the complete ranked list.
 * {@code predictedPosition = 1} means the user thinks this team will finish as champion.
 */
@Entity
@Table(name = "league_prediction_rank",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"league_prediction_id", "team_id"}),
           @UniqueConstraint(columnNames = {"league_prediction_id", "predicted_position"})
       })
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LeaguePredictionRank {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "league_prediction_id", nullable = false)
    private LeaguePrediction leaguePrediction;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    /** 1 = champion, n = last place (where n = league.totalTeams). */
    @Column(name = "predicted_position", nullable = false)
    private Integer predictedPosition;
}
