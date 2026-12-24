package com.gresk.modules.contract.domain.port.out;

import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.valueobject.Logo;

/** Pinta un contrato en PDF. */
public interface ContractPdfRendererPort {

    /**
     * @param artistName {@code null} si no se sabe
     * @param logo       {@code null} si no lleva
     */
    byte[] render(Contract contract, String artistName, Logo logo);
}
