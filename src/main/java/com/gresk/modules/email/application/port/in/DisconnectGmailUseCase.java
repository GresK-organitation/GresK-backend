package com.gresk.modules.email.application.port.in;

import java.util.UUID;

/** Olvida las credenciales. Los correos que ya se habían leído se quedan. */
public interface DisconnectGmailUseCase {

    void execute(UUID promoterId);
}
