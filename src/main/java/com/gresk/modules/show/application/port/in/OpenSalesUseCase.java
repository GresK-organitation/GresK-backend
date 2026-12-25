package com.gresk.modules.show.application.port.in;

import com.gresk.modules.show.domain.model.Show;

import java.util.UUID;

/** Abre la venta: publica el evento de la ficha de venta. */
public interface OpenSalesUseCase {
    Show execute(UUID showId, UUID promoterId);
}
