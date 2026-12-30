package com.gresk.modules.musicdna.application.port.in;

import com.gresk.modules.musicdna.domain.model.AudienceDnaInsight;

import java.util.UUID;

/** El ADN musical medio de quienes han entrado en un concierto de la promotora. */
public interface GetEventAudienceDnaUseCase {

    AudienceDnaInsight execute(UUID eventId, UUID promoterId);
}
