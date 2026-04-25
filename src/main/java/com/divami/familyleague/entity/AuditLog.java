package com.divami.familyleague.entity;

import com.divami.familyleague.entity.enums.AuditAction;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Immutable audit trail for every data-change operation in the system.
 * Written automatically by the service layer (or a Spring AOP interceptor).
 * Records are never deleted — they serve as a forensic log.
 *
 * {@code oldValue} and {@code newValue} hold JSON snapshots of the entity state
 * before and after the change respectively.
 */
@Entity
@Table(name = "audit_log")
@EntityListeners(AuditingEntityListener.class)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Class name of the entity that changed e.g. "match_result", "league_prediction". */
    @Column(name = "entity_type", nullable = false, length = 100)
    private String entityType;

    /** Primary key of the entity record that was changed. */
    @Column(name = "entity_id", nullable = false)
    private Long entityId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AuditAction action;

    /** The authenticated user who triggered this change. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "performed_by")
    private User performedBy;

    /** JSON representation of the entity state before this change. Null for CREATE actions. */
    @Column(name = "old_value", columnDefinition = "TEXT")
    private String oldValue;

    /** JSON representation of the entity state after this change. Null for DELETE actions. */
    @Column(name = "new_value", columnDefinition = "TEXT")
    private String newValue;

    @CreatedDate
    @Column(name = "performed_at", updatable = false)
    private LocalDateTime performedAt;

    /** Request origin IP for security tracing. */
    @Column(name = "ip_address", length = 45)
    private String ipAddress;
}
