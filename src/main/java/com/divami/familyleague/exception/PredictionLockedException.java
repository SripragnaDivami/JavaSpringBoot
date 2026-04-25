package com.divami.familyleague.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a user attempts to create or edit a prediction after the lock time.
 * The prediction lock is enforced at the service layer (not just the DB level)
 * to return a meaningful error to the client.
 */
@ResponseStatus(HttpStatus.CONFLICT)
public class PredictionLockedException extends RuntimeException {

    public PredictionLockedException(String message) {
        super(message);
    }
}
