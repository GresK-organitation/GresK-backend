package com.gresk.modules.contract.application.usecase;

import java.util.UUID;
import com.gresk.modules.contract.application.command.CreateClauseTemplateCommand;
import com.gresk.modules.contract.domain.model.ClauseTemplate;
import com.gresk.modules.contract.domain.port.out.ClauseTemplateRepositoryPort;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CreateCustomClauseTemplateUseCase {

    private final ClauseTemplateRepositoryPort clauseTemplateRepository;

    public ClauseTemplate execute(CreateClauseTemplateCommand cmd) {
        ClauseTemplate template = ClauseTemplate.createCustom(
                PromoterId.of(cmd.promoterId()), codeFor(cmd.code()), cmd.category(), cmd.title(),
                cmd.contentTemplate(), cmd.applicableTypes(), cmd.jurisdictionScope());
        return clauseTemplateRepository.save(template);
    }

    private static String codeFor(String requested) {
        return requested != null && !requested.isBlank() ? requested : "CUSTOM-" + UUID.randomUUID();
    }
}
