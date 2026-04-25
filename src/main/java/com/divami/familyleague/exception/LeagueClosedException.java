package com.divami.familyleague.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when any write operation (even by admin) is attempted on a CLOSED league.
 * Closed leagues are permanently read-only per the business rules.
 */
@ResponseStatus(HttpStatus.FORBIDDEN)
public class LeagueClosedException extends RuntimeException {

    public LeagueClosedException(Object leagueId) {
        super("League is closed and cannot be modified: " + leagueId);
    }
}
