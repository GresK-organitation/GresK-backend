package com.gresk.modules.social.domain.exception;

import com.gresk.shared.domain.exception.DomainException;

public class CannotFollowSelfException extends DomainException {
    public CannotFollowSelfException(String message) { super(message); }
}
