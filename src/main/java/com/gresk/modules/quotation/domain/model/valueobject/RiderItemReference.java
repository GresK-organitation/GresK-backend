package com.gresk.modules.quotation.domain.model.valueobject;

import java.util.UUID;

/** De qué ítem de qué rider sale una línea. */
public record RiderItemReference(RiderType riderType, UUID riderId, UUID lineItemId) {}
