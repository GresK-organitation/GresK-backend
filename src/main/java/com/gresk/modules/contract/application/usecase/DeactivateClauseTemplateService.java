package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.application.port.in.DeactivateClauseTemplateUseCase;
import com.gresk.modules.contract.domain.model.ClauseTemplate;
import com.gresk.modules.contract.domain.port.out.ClauseTemplateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class DeactivateClauseTemplateService implements DeactivateClauseTemplateUseCase {

    private final OwnedClauseTemplates ownedClauses;
    private final ClauseTemplateRepository clauses;

    @Override
    public void execute(UUID templateId, UUID promoterId) {
        ClauseTemplate template = ownedClauses.find(templateId, promoterId);
        template.deactivate();
        clauses.save(template);
    }
}
