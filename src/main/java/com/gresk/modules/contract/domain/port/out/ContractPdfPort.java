package com.gresk.modules.contract.domain.port.out;

import com.gresk.modules.contract.domain.model.Contract;

/** Pinta un contrato en PDF. */
public interface ContractPdfPort {

    byte[] generate(Contract contract);
}
