package com.gresk.modules.contract.application.port.in;

import com.gresk.modules.contract.domain.model.ClauseTemplate;
import com.gresk.modules.contract.domain.model.valueobject.ClauseContent;

import java.util.UUID;

public interface UpdateClauseTemplateUseCase {

    /** Los contratos que ya la usan no cambian. */
    ClauseTemplate execute(UUID templateId, UUID promoterId, ClauseContent content);
}
