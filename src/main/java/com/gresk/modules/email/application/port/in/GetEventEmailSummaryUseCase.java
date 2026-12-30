package com.gresk.modules.email.application.port.in;

import com.gresk.modules.email.application.dto.EventEmailSummary;

import java.util.UUID;

/** Lo que se sabe de un evento por sus correos: cuántos hay, de qué tipo, los datos que se han sacado y su rider. */
public interface GetEventEmailSummaryUseCase {

    EventEmailSummary execute(UUID eventId, UUID promoterId);
}
