package com.gresk.modules.contract.application.port.in;

import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.shared.domain.share.DocumentDelivery;

import java.util.UUID;

public interface SendContractByEmailUseCase {

    /** Lo envía desde el Gmail de la promotora. Un borrador pasa a enviado solo si el correo sale. */
    Contract execute(UUID contractId, UUID promoterId, DocumentDelivery delivery);
}
