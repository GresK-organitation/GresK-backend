package com.gresk.modules.discovery.domain.exception;

import com.gresk.modules.user.domain.model.UserId;

/** Se ha superado el máximo de votos "Bring Them" que un usuario puede levantar por día. */
public class DemandVoteRateLimitExceededException extends RuntimeException {

    public DemandVoteRateLimitExceededException(UserId userId) {
        super("User " + userId.value() + " has exceeded the daily Bring Them vote cap");
    }

    public DemandVoteRateLimitExceededException(UserId userId, String message) {
        super(message + " (user " + userId.value() + ")");
    }
}
