package com.gresk.modules.booking.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

import java.util.UUID;

/** El hito ya está hecho: no se puede volver a completar ni omitir. */
public class MilestoneAlreadyCompletedException extends BusinessRuleException {

    public MilestoneAlreadyCompletedException(UUID milestoneId) {
        super("MILESTONE_ALREADY_COMPLETED", "El hito " + milestoneId + " ya está completado");
    }
}
