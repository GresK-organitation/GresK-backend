package com.gresk.modules.contract.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

public class ClauseTemplateNotOwnedException extends ForbiddenException {
    public ClauseTemplateNotOwnedException() {
        super("CLAUSE_TEMPLATE_NOT_OWNED", "You do not have permission to modify this clause template");
    }
}
