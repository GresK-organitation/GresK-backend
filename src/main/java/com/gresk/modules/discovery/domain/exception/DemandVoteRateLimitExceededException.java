package com.gresk.modules.discovery.domain.exception;

import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.domain.exception.ErrorCategory;
import com.gresk.modules.user.domain.model.UserId;

/** Se ha superado el máximo de votos "Bring Them" que un usuario puede levantar por día. */
public class DemandVoteRateLimitExceededException extends DomainException {

    public DemandVoteRateLimitExceededException(UserId userId) {
        super(ErrorCategory.RATE_LIMITED, "DEMAND_VOTE_RATE_LIMIT_EXCEEDED", "User " + userId.value() + " has exceeded the daily Bring Them vote cap");
    }

    public DemandVoteRateLimitExceededException(UserId userId, String message) {
        super(ErrorCategory.RATE_LIMITED, "DEMAND_VOTE_RATE_LIMIT_EXCEEDED", message + " (user " + userId.value() + ")");
    }
}
