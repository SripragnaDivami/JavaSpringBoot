package com.divami.familyleague.dto.request;

import com.divami.familyleague.entity.enums.EmailEventType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/** Payload for POST /api/admin/notifications — schedule a bulk communication job. */
@Data
public class BulkNotificationRequest {

    /** Optional league scope; null means the message is league-agnostic. */
    private Long leagueId;

    @NotNull(message = "Event type is required")
    private EmailEventType eventType;

    @NotEmpty(message = "Custom message must not be empty")
    private String customMessage;

    @NotEmpty(message = "At least one target user must be specified")
    private List<Long> targetUserIds;

    @NotNull(message = "Scheduled time is required")
    @Future(message = "Notification must be scheduled in the future")
    private LocalDateTime scheduledAt;
}
