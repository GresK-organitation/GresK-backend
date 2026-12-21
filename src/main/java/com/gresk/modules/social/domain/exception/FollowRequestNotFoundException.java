package com.gresk.modules.social.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class FollowRequestNotFoundException extends NotFoundException {
    public FollowRequestNotFoundException(String message) { super("FOLLOW_REQUEST_NOT_FOUND", message); }
}
