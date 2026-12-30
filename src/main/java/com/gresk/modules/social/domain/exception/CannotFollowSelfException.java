package com.gresk.modules.social.domain.exception;

import com.gresk.shared.domain.exception.ValidationException;

public class CannotFollowSelfException extends ValidationException {

    public CannotFollowSelfException() {
        super("CANNOT_FOLLOW_SELF", "No puedes seguirte a ti.");
    }
}
