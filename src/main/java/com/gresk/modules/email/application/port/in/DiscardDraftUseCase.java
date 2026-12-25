package com.gresk.modules.email.application.port.in;

import java.util.UUID;

/** La promotora no quiere el borrador: ya no se puede enviar. Uno enviado no se puede descartar. */
public interface DiscardDraftUseCase {

    void execute(UUID draftId, UUID promoterId);
}
