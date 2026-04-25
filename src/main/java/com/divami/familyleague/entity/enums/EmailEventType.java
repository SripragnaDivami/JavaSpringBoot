package com.divami.familyleague.entity.enums;

/** Classifies the trigger reason for every email stored in email_log. */
public enum EmailEventType {
    MATCH_REMINDER,
    RESULT_ALERT,
    BULK,
    LEADERBOARD_UPDATE,
    INVITE,
    PREDICTION_LOCK_WARNING
}
