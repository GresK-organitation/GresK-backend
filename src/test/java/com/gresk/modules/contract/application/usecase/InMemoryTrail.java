package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.domain.model.AuditTrailEntry;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.valueobject.AuditAction;
import com.gresk.modules.contract.domain.port.out.AuditTrailRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.ContractId;

import java.util.ArrayList;
import java.util.List;

class InMemoryTrail implements AuditTrailRepository {

    private final List<AuditTrailEntry> entries = new ArrayList<>();

    /** Lo anotado de un contrato, en el orden en que ocurrió. */
    List<AuditAction> actions(Contract contract) {
        return entries.stream().filter(entry -> entry.contractId().equals(contract.getId())).map(AuditTrailEntry::action).toList();
    }

    @Override
    public void append(AuditTrailEntry entry) {
        entries.add(entry);
    }

    @Override
    public PageResult<AuditTrailEntry> findPage(ContractId contractId, PageQuery page) {
        return InMemoryContracts.page(entries.stream().filter(entry -> entry.contractId().equals(contractId)).toList().reversed(), page);
    }
}
