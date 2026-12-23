package com.gresk.modules.discovery.domain.exception;

import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.domain.exception.ErrorCategory;

/** Esa persona ya ha dado hoy todos los votos que se permiten. */
public class DemandVoteRateLimitExceededException extends DomainException {

    public DemandVoteRateLimitExceededException(int cap) {
        super(ErrorCategory.RATE_LIMITED, "DEMAND_VOTE_RATE_LIMIT_EXCEEDED", "Se ha llegado al máximo de " + cap + " votos al día");
    }
}
