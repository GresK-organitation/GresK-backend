package com.gresk.modules.quotation.application.port.in;

import com.gresk.modules.quotation.domain.model.EventQuote;

import java.util.UUID;

/** Decide a mano qué precio de qué proveedor va en una línea. */
public interface AssignSupplierUseCase {

    /**
     * @throws com.gresk.shared.domain.exception.NotFoundException                            si la cotización, la línea, el proveedor o el precio
     *                                                                                        no existen o son de otra promotora
     * @throws com.gresk.modules.quotation.domain.exception.QuoteAlreadyConfirmedException si ya está confirmada
     * @throws com.gresk.modules.quotation.domain.exception.QuoteCurrencyMismatchException si el precio está en otra moneda
     */
    EventQuote execute(UUID eventId, UUID promoterId, UUID lineId, UUID supplierId, UUID catalogItemId);
}
