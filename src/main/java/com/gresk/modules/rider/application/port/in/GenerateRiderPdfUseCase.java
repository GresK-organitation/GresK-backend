package com.gresk.modules.rider.application.port.in;

import com.gresk.modules.rider.application.dto.RiderPdf;

import java.util.UUID;

/** El rider en PDF, con el nombre del artista y el logo de la promotora. */
public interface GenerateRiderPdfUseCase {

    RiderPdf execute(UUID riderId, UUID promoterId);
}
