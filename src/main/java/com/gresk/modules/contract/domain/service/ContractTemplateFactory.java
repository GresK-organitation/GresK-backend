package com.gresk.modules.contract.domain.service;

import com.gresk.modules.contract.domain.model.ClauseTemplate;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.domain.model.valueobject.ContractClause;
import com.gresk.modules.contract.domain.port.out.ClauseTemplateRepository;

import java.util.List;
import java.util.stream.IntStream;

/** Las cláusulas con que empieza un contrato de cada tipo: una copia de las de sistema del catálogo. */
public class ContractTemplateFactory {

    private final ClauseTemplateRepository clauses;

    public ContractTemplateFactory(ClauseTemplateRepository clauses) {
        this.clauses = clauses;
    }

    public List<ContractClause> clausesFor(ContractType type) {
        List<ClauseTemplate> templates = clauses.findSystemByType(type);
        return IntStream.range(0, templates.size())
                .mapToObj(i -> new ContractClause(i + 1, templates.get(i).getContent().title(), templates.get(i).getContent().text()))
                .toList();
    }
}
