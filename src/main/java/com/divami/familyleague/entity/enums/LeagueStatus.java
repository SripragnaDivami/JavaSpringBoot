package com.divami.familyleague.entity.enums;

/**
 * Lifecycle states of a league season.
 * UPCOMING  - created but first match hasn't started yet; predictions are open.
 * ACTIVE    - at least one match has been played; predictions may still be open for future matches.
 * CLOSED    - admin has finalised results; the league is fully read-only for everyone.
 */
public enum LeagueStatus {
    UPCOMING,
    ACTIVE,
    CLOSED
}
