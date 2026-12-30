package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.application.port.in.ShareContractUseCase;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.valueobject.AuditAction;
import com.gresk.modules.contract.domain.service.ContractHistory;
import com.gresk.shared.domain.share.ShareLink;
import com.gresk.shared.domain.share.ShareLinks;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ShareContractService implements ShareContractUseCase {

    private final OwnedContracts ownedContracts;
    private final ShareLinks shareLinks;
    private final ContractHistory history;

    @Override
    @Transactional(readOnly = true)
    public ShareLink find(UUID contractId, UUID promoterId) {
        return shareLinks.find(ownedContracts.find(contractId, promoterId));
    }

    @Override
    public Contract open(UUID contractId, UUID promoterId, Integer days) {
        return ownedContracts.change(contractId, promoterId, contract -> {
            String before = contract.getShareToken();
            String token = shareLinks.open(contract, days);
            if (!token.equals(before)) history.record(contract, AuditAction.SHARE_LINK_GENERATED);
        });
    }

    @Override
    public void revoke(UUID contractId, UUID promoterId) {
        ownedContracts.change(contractId, promoterId, contract -> {
            if (contract.getShareToken() != null) history.record(contract, AuditAction.SHARE_LINK_REVOKED);
            shareLinks.revoke(contract);
        });
    }
}
