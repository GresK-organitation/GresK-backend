package com.gresk.modules.social.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class UserNotFoundException extends NotFoundException {
    public UserNotFoundException(String message) { super("USER_NOT_FOUND", message); }
}
