package com.gresk.modules.show.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;
import com.gresk.modules.show.domain.model.ShowStatus;

public class InvalidShowStatusTransitionException extends BusinessRuleException {
    public InvalidShowStatusTransitionException(ShowStatus from, ShowStatus to) {
        super("INVALID_SHOW_STATUS_TRANSITION", "Cannot transition show from " + from + " to " + to);
    }
}
