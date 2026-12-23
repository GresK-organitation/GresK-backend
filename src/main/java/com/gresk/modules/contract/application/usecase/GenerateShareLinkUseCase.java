package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.domain.exception.ContractNotFoundException;
import com.gresk.modules.contract.domain.exception.ContractNotOwnedException;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.valueobject.AuditAction;
import com.gresk.modules.contract.domain.port.out.ContractRepositoryPort;
import com.gresk.modules.contract.domain.service.ContractHistory;
import com.gresk.shared.domain.id.ContractId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.share.ShareLink;
import com.gresk.shared.domain.share.ShareLinks;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** El enlace público de un contrato: crearlo o renovarlo, verlo y revocarlo. */
@Service
@RequiredArgsConstructor
@Transactional
public class GenerateShareLinkUseCase {

    private final ContractRepositoryPort contractRepository;
    private final ShareLinks shareLinks;
    private final ContractHistory history;

    /** @param days validez, como en {@link ShareLinks#open} */
    public String execute(String contractId, String promoterId, Integer days) {
        Contract contract = owned(contractId, promoterId);
        String token = shareLinks.open(contract, days);
        contractRepository.save(contract);
        return token;
    }

    public void revoke(String contractId, String promoterId) {
        Contract contract = owned(contractId, promoterId);
        shareLinks.revoke(contract);
        history.record(contract, AuditAction.SHARE_LINK_REVOKED, promoterId);
        contractRepository.save(contract);
    }

    @Transactional(readOnly = true)
    public ShareLink info(String contractId, String promoterId) {
        return shareLinks.find(owned(contractId, promoterId));
    }

    private Contract owned(String contractId, String promoterId) {
        Contract contract = contractRepository.findById(ContractId.of(contractId))
                .orElseThrow(() -> new ContractNotFoundException(contractId));
        if (!contract.getPromoterId().equals(PromoterId.of(promoterId))) {
            throw new ContractNotOwnedException();
        }
        return contract;
    }
}
