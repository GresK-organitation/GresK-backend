package com.gresk.modules.promoter.application.port.in;

import com.gresk.modules.promoter.application.command.UpdatePromoterProfileCommand;

import java.util.UUID;

/** Edita el perfil de una promotora con la cuenta activa. No cambia el teléfono, la web ni el email. */
public interface UpdatePromoterProfileUseCase {

    void execute(UUID promoterId, UpdatePromoterProfileCommand command);
}
