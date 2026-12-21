package com.gresk.modules.show.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

public class ShowNotOwnedException extends ForbiddenException {
    public ShowNotOwnedException() {
        super("SHOW_NOT_OWNED", "You do not have permission to access this show");
    }
}
