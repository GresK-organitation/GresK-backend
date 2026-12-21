package com.gresk.modules.user.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;
import com.gresk.shared.domain.id.UserId;

public class UserNotFoundException extends NotFoundException {
    public UserNotFoundException(UserId id) {
        super("USER_NOT_FOUND", "User not found: " + id.value());
    }
}
