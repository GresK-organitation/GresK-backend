package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.application.dto.ContractPdf;
import com.gresk.modules.contract.application.dto.ContractWithLook;
import com.gresk.modules.contract.application.port.in.GenerateContractPdfUseCase;
import com.gresk.modules.contract.domain.port.out.ContractPdfRendererPort;
import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

/** Sin transacción: pintar el PDF lleva un rato y no necesita la base de datos. */
@Service
@RequiredArgsConstructor
public class GenerateContractPdfService implements GenerateContractPdfUseCase {

    private final OwnedContracts ownedContracts;
    private final ContractLooks looks;
    private final ContractPdfRendererPort renderer;

    @Override
    @Timed("gresk.usecase")
    public ContractPdf execute(UUID contractId, UUID promoterId) {
        ContractWithLook found = looks.of(ownedContracts.find(contractId, promoterId));
        return new ContractPdf(found.contract(), renderer.render(found.contract(), found.artistName(), found.logo()));
    }
}
