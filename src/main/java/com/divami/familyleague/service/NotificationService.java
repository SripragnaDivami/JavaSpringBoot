package com.divami.familyleague.service;

import com.divami.familyleague.dto.request.BulkNotificationRequest;
import com.divami.familyleague.dto.response.PagedResponse;
import com.divami.familyleague.entity.NotificationConfig;
import org.springframework.data.domain.Pageable;

/**
 * Admin-facing service for creating and listing bulk notification jobs.
 * The actual email dispatch is handled by {@link EmailService} which is called
 * by the scheduled job ({@code NotificationScheduler}) at the configured {@code scheduledAt} time.
 */
public interface NotificationService {

    /** Creates a new bulk notification job (stores it with status PENDING). */
    NotificationConfig createNotification(BulkNotificationRequest request, String adminUsername);

    /** Paginated list of all notification configs created by the calling admin. */
    PagedResponse<NotificationConfig> getNotifications(String adminUsername, Pageable pageable);

    /**
     * Called by the scheduler — dispatches all PENDING jobs whose scheduled time has passed.
     * Delegates to {@link EmailService#dispatchBulkNotification} for each due job.
     */
    void processPendingNotifications();
}
