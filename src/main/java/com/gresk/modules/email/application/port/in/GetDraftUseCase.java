package com.gresk.modules.email.application.port.in;

import com.gresk.modules.email.application.dto.DraftDetail;

import java.util.UUID;

/** Un borrador y el correo al que contesta. */
public interface GetDraftUseCase {

    DraftDetail execute(UUID draftId, UUID promoterId);
}
