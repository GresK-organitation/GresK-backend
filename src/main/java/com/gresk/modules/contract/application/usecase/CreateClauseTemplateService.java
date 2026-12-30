package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.application.port.in.CreateClauseTemplateUseCase;
import com.gresk.modules.contract.domain.model.ClauseTemplate;
import com.gresk.modules.contract.domain.model.valueobject.ClauseContent;
import com.gresk.modules.contract.domain.port.out.ClauseTemplateRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CreateClauseTemplateService implements CreateClauseTemplateUseCase {

    private final ClauseTemplateRepository clauses;

    @Override
    public ClauseTemplate execute(UUID promoterId, ClauseContent content) {
        return clauses.save(ClauseTemplate.create(PromoterId.of(promoterId), content));
    }
}
