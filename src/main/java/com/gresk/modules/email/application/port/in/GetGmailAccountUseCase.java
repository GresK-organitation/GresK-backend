package com.gresk.modules.email.application.port.in;

import com.gresk.modules.email.domain.model.GmailAccount;

import java.util.Optional;
import java.util.UUID;

/** El Gmail conectado y cómo le va. Vacío si la promotora no ha conectado ninguno. */
public interface GetGmailAccountUseCase {

    Optional<GmailAccount> execute(UUID promoterId);
}
