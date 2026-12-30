package com.gresk.modules.logistics.application.port.in;

import java.util.UUID;

public interface GenerateTourBookPdfUseCase {

    byte[] execute(UUID tourId, UUID promoterId);
}
