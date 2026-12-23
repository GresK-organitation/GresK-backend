package com.gresk.modules.social.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

/** No hay ninguna solicitud pendiente de esa persona. */
public class FollowRequestNotFoundException extends NotFoundException {

    public FollowRequestNotFoundException() {
        super("FOLLOW_REQUEST_NOT_FOUND", "Esta solicitud ya no está pendiente.");
    }
}
