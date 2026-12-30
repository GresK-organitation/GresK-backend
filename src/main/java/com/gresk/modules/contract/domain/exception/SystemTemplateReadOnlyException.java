package com.gresk.modules.contract.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

/** Las cláusulas y plantillas de GresK las ven todas las promotoras, pero no las cambia ninguna. */
public class SystemTemplateReadOnlyException extends ForbiddenException {

    public SystemTemplateReadOnlyException() {
        super("SYSTEM_TEMPLATE_READ_ONLY", "System templates cannot be modified");
    }
}
