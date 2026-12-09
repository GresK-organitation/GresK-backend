package com.gresk.modules.email.domain.model;

import java.util.UUID;

/** Producción y/o ficha pública a la que ya está vinculado un hilo de correo. */
public record ThreadLink(UUID showId, UUID eventId) {}
