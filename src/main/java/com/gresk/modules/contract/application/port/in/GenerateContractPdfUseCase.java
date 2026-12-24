package com.gresk.modules.contract.application.port.in;

import com.gresk.modules.contract.application.dto.ContractPdf;

import java.util.UUID;

/** El PDF del contrato tal como está ahora, sin firmar. */
public interface GenerateContractPdfUseCase {

    ContractPdf execute(UUID contractId, UUID promoterId);
}
