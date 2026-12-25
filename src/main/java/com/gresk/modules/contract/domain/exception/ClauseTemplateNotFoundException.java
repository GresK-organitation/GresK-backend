package com.gresk.modules.contract.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

public class ClauseTemplateNotFoundException extends NotFoundException {

    public ClauseTemplateNotFoundException(UUID id) {
        super("CLAUSE_TEMPLATE_NOT_FOUND", "Clause template not found: " + id);
    }
}
