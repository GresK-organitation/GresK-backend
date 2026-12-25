package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.application.port.in.UpdateClauseTemplateUseCase;
import com.gresk.modules.contract.domain.model.ClauseTemplate;
import com.gresk.modules.contract.domain.model.valueobject.ClauseContent;
import com.gresk.modules.contract.domain.port.out.ClauseTemplateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateClauseTemplateService implements UpdateClauseTemplateUseCase {

    private final OwnedClauseTemplates ownedClauses;
    private final ClauseTemplateRepository clauses;

    @Override
    public ClauseTemplate execute(UUID templateId, UUID promoterId, ClauseContent content) {
        ClauseTemplate template = ownedClauses.find(templateId, promoterId);
        template.revise(content);
        return clauses.save(template);
    }
}
