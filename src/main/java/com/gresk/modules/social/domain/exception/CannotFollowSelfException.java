package com.gresk.modules.social.domain.exception;

import com.gresk.shared.domain.exception.ValidationException;

public class CannotFollowSelfException extends ValidationException {
    public CannotFollowSelfException(String message) { super("CANNOT_FOLLOW_SELF", message); }
}
