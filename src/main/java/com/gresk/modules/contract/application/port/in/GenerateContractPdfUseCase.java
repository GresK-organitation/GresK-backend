package com.gresk.modules.contract.application.port.in;

import com.gresk.modules.contract.application.dto.ContractPdf;

import java.util.UUID;

public interface GenerateContractPdfUseCase {

    ContractPdf execute(UUID contractId, UUID promoterId);
}
