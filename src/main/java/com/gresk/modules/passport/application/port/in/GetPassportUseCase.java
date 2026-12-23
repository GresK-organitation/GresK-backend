package com.gresk.modules.passport.application.port.in;

import com.gresk.modules.passport.application.dto.PassportDetails;

import java.util.UUID;

/** Un fan consulta su pasaporte. */
public interface GetPassportUseCase {

    PassportDetails execute(UUID userId);
}
