package com.gresk.modules.email.infrastructure.web.dto;

import java.util.UUID;

/** Indica exactamente una opción: {@code eventId}, {@code showId} o {@code general=true}. */
public record LinkEmailRequest(UUID eventId, UUID showId, Boolean general) {}
