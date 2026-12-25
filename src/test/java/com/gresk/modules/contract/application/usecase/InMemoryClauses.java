package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.domain.model.ClauseTemplate;
import com.gresk.modules.contract.domain.model.ClauseTemplateId;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.domain.port.out.ClauseTemplateRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

class InMemoryClauses implements ClauseTemplateRepository {

    private final Map<ClauseTemplateId, ClauseTemplate> clauses = new LinkedHashMap<>();

    @Override
    public ClauseTemplate save(ClauseTemplate template) {
        clauses.put(template.getId(), template);
        return template;
    }

    @Override
    public Optional<ClauseTemplate> findVisible(ClauseTemplateId id, PromoterId promoterId) {
        return Optional.ofNullable(clauses.get(id)).filter(clause -> clause.isSystem() || clause.getPromoterId().equals(promoterId));
    }

    @Override
    public List<ClauseTemplate> findSystemByType(ContractType type) {
        return clauses.values().stream().filter(clause -> clause.isSystem() && clause.isActive() && isFor(clause, type)).toList();
    }

    @Override
    public PageResult<ClauseTemplate> findPage(PromoterId promoterId, ContractType type, PageQuery page) {
        List<ClauseTemplate> own = clauses.values().stream().filter(clause -> promoterId.equals(clause.getPromoterId()) && clause.isActive())
                .filter(clause -> type == null || isFor(clause, type)).toList();
        List<ClauseTemplate> system = type == null ? List.of() : findSystemByType(type);
        return InMemoryContracts.page(Stream.concat(system.stream(), own.stream()).toList(), page);
    }

    private static boolean isFor(ClauseTemplate clause, ContractType type) {
        return clause.getContent().applicableTypes().contains(type);
    }
}
