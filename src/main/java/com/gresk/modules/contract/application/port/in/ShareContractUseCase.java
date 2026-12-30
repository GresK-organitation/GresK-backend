package com.gresk.modules.contract.application.port.in;

import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.shared.domain.share.ShareLink;
import com.gresk.shared.domain.share.ShareLinks;

import java.util.UUID;

/** El enlace público de un contrato. */
public interface ShareContractUseCase {

    /** Sin token si no se ha compartido. */
    ShareLink find(UUID contractId, UUID promoterId);

    /**
     * Crea el enlace, o le cambia la validez si ya funciona.
     *
     * @param days como en {@link ShareLinks#open}
     */
    Contract open(UUID contractId, UUID promoterId, Integer days);

    void revoke(UUID contractId, UUID promoterId);
}
