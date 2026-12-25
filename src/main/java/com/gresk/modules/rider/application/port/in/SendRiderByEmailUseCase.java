package com.gresk.modules.rider.application.port.in;

import com.gresk.shared.domain.share.DocumentDelivery;

import java.util.UUID;

/** Envía el rider desde el Gmail de la promotora, en PDF, con el enlace o con los dos. */
public interface SendRiderByEmailUseCase {

    void execute(UUID riderId, UUID promoterId, DocumentDelivery delivery);
}
