package com.divami.familyleague.entity;

import com.divami.familyleague.entity.enums.InviteStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Admin-to-user invite for a league.
 * Status flow: PENDING → ACCEPTED or DECLINED.
 * Accepting automatically creates a {@link LeagueMember} record for the invited user.
 */
@Entity
@Table(name = "league_invite",
       uniqueConstraints = @UniqueConstraint(columnNames = {"league_id", "invited_user_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LeagueInvite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "league_id", nullable = false)
    private League league;

    /** Admin who sent the invite. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invited_by", nullable = false)
    private User invitedBy;

    /** User who received the invite. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invited_user_id", nullable = false)
    private User invitedUser;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private InviteStatus status = InviteStatus.PENDING;

    @Column(name = "invited_at", updatable = false)
    @Builder.Default
    private LocalDateTime invitedAt = LocalDateTime.now();

    /** Populated when the user accepts or declines. */
    @Column(name = "responded_at")
    private LocalDateTime respondedAt;
}
