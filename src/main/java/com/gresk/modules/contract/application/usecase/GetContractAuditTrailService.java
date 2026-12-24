package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.application.port.in.GetContractAuditTrailUseCase;
import com.gresk.modules.contract.domain.model.AuditTrailEntry;
import com.gresk.modules.contract.domain.port.out.AuditTrailRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetContractAuditTrailService implements GetContractAuditTrailUseCase {

    private final OwnedContracts ownedContracts;
    private final AuditTrailRepository trail;

    @Override
    public PageResult<AuditTrailEntry> execute(UUID contractId, UUID promoterId, PageQuery page) {
        return trail.findPage(ownedContracts.find(contractId, promoterId).getId(), page);
    }
}
