package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.domain.model.valueobject.AuditAction;
import com.gresk.modules.contract.domain.service.ContractHistory;
import com.gresk.shared.infrastructure.share.ShareLinks;
import com.gresk.modules.contract.domain.exception.ContractNotFoundException;
import com.gresk.modules.contract.domain.exception.ContractNotOwnedException;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.ContractId;
import com.gresk.modules.contract.domain.port.out.ContractRepositoryPort;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("contractGenerateShareLinkUseCase")
@RequiredArgsConstructor
@Transactional
public class GenerateShareLinkUseCase {

    private final ContractRepositoryPort contractRepository;
    private final ShareLinks shareLinks;
    private final ContractHistory history;

    public String execute(String contractId, String promoterId, Integer days) {
        return open(owned(contractId, promoterId), days);
    }

    /** @param days validez; null = no cambiar la de un enlace que ya funciona (30 si es nuevo) */
    public String open(Contract contract, Integer days) {
        // Un enlace caducado no revive: se sustituye por otro.
        if (contract.getShareToken() != null && shareLinks.isExpired(contract.getShareToken())) {
            shareLinks.forget(contract.getShareToken());
            contract.revokeShareToken();
        }
        boolean fresh = contract.getShareToken() == null;
        String token = contract.generateShareToken();
        contractRepository.save(contract);
        if (days != null || fresh) shareLinks.expireIn(token, days != null ? days : ShareLinks.DEFAULT_DAYS);
        return token;
    }

    public void revoke(String contractId, String promoterId) {
        Contract contract = owned(contractId, promoterId);
        shareLinks.forget(contract.getShareToken());
        contract.revokeShareToken();
        history.record(contract, AuditAction.SHARE_LINK_REVOKED, promoterId);
        contractRepository.save(contract);
    }

    public ShareLinks.Info info(String contractId, String promoterId) {
        return shareLinks.info(owned(contractId, promoterId).getShareToken());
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
