package com.gresk.modules.quotation.application.port.in;

import com.gresk.modules.quotation.application.dto.SupplierSuggestion;

import java.util.List;
import java.util.UUID;

/** Para cada línea sin proveedor de una cotización en borrador, el más barato de su categoría. */
public interface SuggestSuppliersUseCase {

    /**
     * @return sin las líneas para las que no hay ningún precio en esa moneda
     * @throws com.gresk.modules.quotation.domain.exception.EventQuoteNotFoundException si no tiene o es de otra promotora
     */
    List<SupplierSuggestion> execute(UUID eventId, UUID promoterId);
}
