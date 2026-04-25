package com.divami.familyleague.service;

import com.divami.familyleague.entity.enums.EmailEventType;

/**
 * Abstraction for sending emails and persisting them to {@link com.divami.familyleague.entity.EmailLog}.
 * All send methods are executed asynchronously so they don't block the calling thread.
 * Every dispatch (success or failure) writes a row to email_log for audit compliance.
 */
public interface EmailService {

    /** Sends a single email and logs it. */
    void sendEmail(String to, String subject, String body, EmailEventType eventType, Long userId);

    /**
     * Sends a prediction reminder to a user who hasn't predicted for an upcoming match.
     * Triggered by the scheduled job that runs before prediction windows close.
     */
    void sendPredictionReminder(Long userId, Long matchId);

    /** Notifies admin that a match result has been entered and scoring is underway. */
    void sendResultAlert(String adminEmail, Long matchId);

    /** Notifies admin that the async leaderboard recalculation job has completed. */
    void sendLeaderboardUpdateAlert(String adminEmail, Long leagueId);

    /** Dispatches a bulk notification job to all targeted users. */
    void dispatchBulkNotification(Long notificationConfigId);
}
