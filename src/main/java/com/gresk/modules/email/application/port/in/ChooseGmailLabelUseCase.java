package com.gresk.modules.email.application.port.in;

import com.gresk.modules.email.domain.model.GmailAccount;

import java.util.UUID;

/** Elige qué conversaciones puede leer GresK: las que lleven esa etiqueta. */
public interface ChooseGmailLabelUseCase {

    GmailAccount execute(UUID promoterId, String labelId);
}
