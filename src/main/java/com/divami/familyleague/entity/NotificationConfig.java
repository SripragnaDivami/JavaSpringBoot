package com.divami.familyleague.entity;

import com.divami.familyleague.entity.enums.EmailEventType;
import com.divami.familyleague.entity.enums.SendStatus;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.List;

/**
 * An admin-created bulk communication job.
 * Admin selects target users and an event type, writes a custom message, and schedules a send time.
 * The scheduling job picks up PENDING records at their {@code scheduledAt} time, sends emails
 * to all {@code targetUserIds}, and writes entries to {@link EmailLog}.
 */
@Entity
@Table(name = "notification_config")
@EntityListeners(AuditingEntityListener.class)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class NotificationConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Admin who created this notification job. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id", nullable = false)
    private User admin;

    /** Optionally scoped to a league; null means targeted at all leagues. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "league_id")
    private League league;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 40)
    private EmailEventType eventType;

    /** The message body written by the admin for this notification campaign. */
    @Column(name = "custom_message", columnDefinition = "TEXT")
    private String customMessage;

    /**
     * List of user IDs to send this notification to.
     * Stored as a PostgreSQL bigint array.
     */
    @ElementCollection
    @CollectionTable(name = "notification_config_targets",
                     joinColumns = @JoinColumn(name = "notification_config_id"))
    @Column(name = "user_id")
    private List<Long> targetUserIds;

    /** When the scheduling job should dispatch this notification. */
    @Column(name = "scheduled_at")
    private LocalDateTime scheduledAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private SendStatus status = SendStatus.PENDING;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
