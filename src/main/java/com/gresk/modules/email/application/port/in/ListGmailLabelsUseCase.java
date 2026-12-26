package com.gresk.modules.email.application.port.in;

import com.gresk.modules.email.domain.model.valueobject.MailLabel;

import java.util.List;
import java.util.UUID;

/** Las etiquetas que la promotora ha creado en su Gmail, por nombre. */
public interface ListGmailLabelsUseCase {

    List<MailLabel> execute(UUID promoterId);
}
