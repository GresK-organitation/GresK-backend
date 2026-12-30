package com.gresk.modules.social.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

/** No existe la persona a la que se quiere seguir. */
public class UserNotFoundException extends NotFoundException {

    public UserNotFoundException() {
        super("USER_NOT_FOUND", "No encontramos a esta persona.");
    }
}
