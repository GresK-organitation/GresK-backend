package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.application.dto.ContractWithLook;
import com.gresk.modules.contract.application.port.in.GetPublicContractUseCase;
import com.gresk.modules.contract.domain.exception.ContractNotFoundException;
import com.gresk.modules.contract.domain.port.out.ContractRepository;
import com.gresk.shared.domain.share.ShareLinks;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class GetPublicContractService implements GetPublicContractUseCase {

    private final ContractRepository contracts;
    private final ContractLooks looks;
    private final ShareLinks shareLinks;

    @Override
    public ContractWithLook execute(String shareToken) {
        return contracts.findByShareToken(shareToken)
                .filter(contract -> contract.getStatus().isPublic())
                .filter(shareLinks::visit)
                .map(looks::of)
                .orElseThrow(ContractNotFoundException::forLink);
    }
}
