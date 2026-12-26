package com.gresk.modules.quotation.application.dto;

import com.gresk.modules.supplier.api.SupplierOfferView;

import java.util.UUID;

/** El precio más barato que hay para una línea que todavía no pone nadie. Elegir es cosa de la promotora. */
public record SupplierSuggestion(UUID lineId, SupplierOfferView offer) {}
