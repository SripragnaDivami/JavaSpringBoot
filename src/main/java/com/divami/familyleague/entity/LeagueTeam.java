package com.divami.familyleague.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Join table tracking which teams participate in a specific league season.
 * A team can appear in many leagues and a league has many teams (many-to-many).
 * Admin adds teams before the league starts; removal is only allowed before ACTIVE status.
 */
@Entity
@Table(name = "league_team",
       uniqueConstraints = @UniqueConstraint(columnNames = {"league_id", "team_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LeagueTeam {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "league_id", nullable = false)
    private League league;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    /** Timestamp when the admin linked this team to the league. */
    @Column(name = "joined_at", updatable = false)
    @Builder.Default
    private LocalDateTime joinedAt = LocalDateTime.now();
}
