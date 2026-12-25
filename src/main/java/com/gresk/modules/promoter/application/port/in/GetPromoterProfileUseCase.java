package com.gresk.modules.promoter.application.port.in;

import com.gresk.modules.promoter.application.dto.PromoterProfile;

import java.util.UUID;

/** El perfil de una promotora con la cuenta activa. */
public interface GetPromoterProfileUseCase {

    PromoterProfile execute(UUID promoterId);
}
