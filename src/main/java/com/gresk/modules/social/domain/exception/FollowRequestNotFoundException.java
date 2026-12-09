package com.gresk.modules.social.domain.exception;

import com.gresk.shared.domain.exception.DomainException;

public class FollowRequestNotFoundException extends DomainException {
    public FollowRequestNotFoundException(String message) { super(message); }
}
