package com.gresk.modules.event.application.port.in;

import com.gresk.modules.event.application.dto.EventDetails;

import java.math.BigDecimal;
import java.util.UUID;

/** Cambia el IVA que lleva dentro el precio de la entrada. Solo afecta a las cuentas de la promotora, no a lo que se cobra. */
public interface ChangeTicketVatRateUseCase {

    EventDetails execute(UUID eventId, UUID promoterId, BigDecimal rate);
}
