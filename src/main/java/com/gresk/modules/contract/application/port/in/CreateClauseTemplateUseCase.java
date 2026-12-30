package com.gresk.modules.contract.application.port.in;

import com.gresk.modules.contract.domain.model.ClauseTemplate;
import com.gresk.modules.contract.domain.model.valueobject.ClauseContent;

import java.util.UUID;

/** Añade una cláusula al catálogo de la promotora. */
public interface CreateClauseTemplateUseCase {

    ClauseTemplate execute(UUID promoterId, ClauseContent content);
}
