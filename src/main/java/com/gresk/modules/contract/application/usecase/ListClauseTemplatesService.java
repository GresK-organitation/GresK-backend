package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.application.port.in.ListClauseTemplatesUseCase;
import com.gresk.modules.contract.domain.model.ClauseTemplate;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.domain.port.out.ClauseTemplateRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListClauseTemplatesService implements ListClauseTemplatesUseCase {

    private final ClauseTemplateRepository clauses;

    @Override
    public PageResult<ClauseTemplate> execute(UUID promoterId, ContractType type, PageQuery page) {
        return clauses.findPage(PromoterId.of(promoterId), type, page);
    }
}
