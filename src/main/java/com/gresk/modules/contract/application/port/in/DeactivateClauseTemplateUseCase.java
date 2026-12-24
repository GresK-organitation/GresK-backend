package com.gresk.modules.contract.application.port.in;

import java.util.UUID;

public interface DeactivateClauseTemplateUseCase {

    /** Deja de ofrecerse. Los contratos que ya la usan no cambian. */
    void execute(UUID templateId, UUID promoterId);
}
