package com.gresk.modules.tastemaker.application.port.in;

import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;

import java.util.UUID;

/** Una cuenta consulta su propio perfil de creador. */
public interface GetMyTastemakerProfileUseCase {

    TastemakerProfile execute(UUID accountId);
}
