package com.gresk.modules.tastemaker.application.port.in;

import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;

import java.util.UUID;

/** Un fan abre el perfil de un creador. */
public interface GetTastemakerUseCase {

    TastemakerProfile execute(UUID tastemakerId);
}
