package com.gresk.modules.show.domain.exception;

import com.gresk.modules.show.domain.model.ShowStatus;
import com.gresk.shared.domain.exception.BusinessRuleException;

/** La producción no puede pasar de un estado al otro o, si son el mismo, ya no se puede editar. */
public class InvalidShowStatusTransitionException extends BusinessRuleException {

    public InvalidShowStatusTransitionException(ShowStatus from, ShowStatus to) {
        super("INVALID_SHOW_STATUS_TRANSITION", "La producción no puede pasar de " + from + " a " + to);
    }
}
