package com.gresk.modules.show.application.command;

/**
 * Ya no lleva {@code genre}: el género se decide en la ficha de venta pública
 * ({@code SetListingDraftCommand}), rellenada antes de llegar a {@code CONFIRMADO}. Abrir venta
 * ahora solo publica el listado que ya existe -- ver {@code Show.openSales}.
 */
public record OpenSalesCommand(String showId, String promoterId) {
}
