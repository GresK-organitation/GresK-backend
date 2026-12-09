package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.domain.model.ContractStatus;
import java.util.EnumSet;
import java.util.Set;
import com.gresk.modules.contract.domain.exception.ContractNotFoundException;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.port.out.ContractRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetPublicContractUseCase {

    private static final Set<ContractStatus> HIDDEN =
            EnumSet.of(ContractStatus.DRAFT, ContractStatus.CANCELLED, ContractStatus.VOIDED);

    private final ContractRepositoryPort contractRepository;

    public Contract execute(String shareToken) {
        // Un borrador o un contrato anulado no se enseña: para quien tiene el enlace, no existe.
        return contractRepository.findByShareToken(shareToken)
                .filter(c -> !HIDDEN.contains(c.getStatus()))
                .orElseThrow(() -> new ContractNotFoundException("token:" + shareToken));
    }
}
