package com.gresk.modules.social.domain.exception;

import com.gresk.shared.domain.exception.DomainException;

public class UserNotFoundException extends DomainException {
    public UserNotFoundException(String message) { super(message); }
}
