package com.divami.familyleague.entity;

import com.divami.familyleague.entity.enums.EmailEventType;
import com.divami.familyleague.entity.enums.SendStatus;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Immutable log of every email sent or attempted by the system.
 * Satisfies the requirement: "all the emails must be available in data store
 * (When, to whom, for what, timestamp, status and so on)".
 * Records are never deleted — they are append-only for compliance and debugging.
 */
@Entity
@Table(name = "email_log")
@EntityListeners(AuditingEntityListener.class)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EmailLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The internal user who received the email (nullable for external/unknown addresses). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    /** Actual recipient email address (de-normalised for query without joining users). */
    @Column(name = "email_to", nullable = false, length = 200)
    private String emailTo;

    @Column(nullable = false, length = 500)
    private String subject;

    /** Category of the email (reminder, result alert, bulk campaign etc.). */
    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 40)
    private EmailEventType eventType;

    /** Full email body snapshot stored for auditing purposes. */
    @Column(name = "body_snapshot", columnDefinition = "TEXT")
    private String bodySnapshot;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private SendStatus status = SendStatus.PENDING;

    /** When the email was queued for sending. */
    @Column(name = "scheduled_at")
    private LocalDateTime scheduledAt;

    /** Actual timestamp when the SMTP send completed. */
    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    /** Populated if the SMTP provider or network returns an error. */
    @Column(name = "failure_reason", columnDefinition = "TEXT")
    private String failureReason;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
