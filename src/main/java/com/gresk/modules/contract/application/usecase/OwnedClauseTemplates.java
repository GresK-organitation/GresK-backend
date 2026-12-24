package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.domain.exception.ClauseTemplateNotFoundException;
import com.gresk.modules.contract.domain.model.ClauseTemplate;
import com.gresk.modules.contract.domain.model.ClauseTemplateId;
import com.gresk.modules.contract.domain.port.out.ClauseTemplateRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Busca las cláusulas que ve una promotora. */
@Component
@RequiredArgsConstructor
class OwnedClauseTemplates {

    private final ClauseTemplateRepository clauses;

    /** Una propia o una de sistema, que después no se deja cambiar. Si es de otra promotora, como si no existiera. */
    ClauseTemplate find(UUID templateId, UUID promoterId) {
        return clauses.findVisible(new ClauseTemplateId(templateId), PromoterId.of(promoterId))
                .orElseThrow(() -> new ClauseTemplateNotFoundException(templateId));
    }
}
