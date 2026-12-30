package com.gresk.modules.email.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/** Indica exactamente una opción: {@code eventId}, {@code showId} o {@code general=true}. */
@Schema(example = """
        {"showId": "3fa85f64-5717-4562-b3fc-2c963f66afa6"}""")
public record LinkEmailRequest(UUID eventId, UUID showId, Boolean general) {}
