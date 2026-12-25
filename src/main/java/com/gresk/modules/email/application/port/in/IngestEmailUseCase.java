package com.gresk.modules.email.application.port.in;

import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.valueobject.IncomingEmail;
import com.gresk.shared.domain.id.PromoterId;

/** Guarda un mensaje de Gmail. El mismo mensaje dos veces se guarda una. */
public interface IngestEmailUseCase {

    EmailMessage execute(PromoterId promoterId, IncomingEmail incoming);
}
