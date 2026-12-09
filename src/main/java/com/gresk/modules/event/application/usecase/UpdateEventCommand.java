package com.gresk.modules.event.application.usecase;

import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Actualización parcial (patch): un campo {@code null} significa "no tocar", nunca "borrar".
 * {@code genres}/{@code artistIds} en {@code null} = no tocar; una lista vacía explícita sí
 * vacía la colección (p.ej. quitar todos los artistas del cartel).
 */
public record UpdateEventCommand(
        String     eventId,
        String     promoterId,
        String     title,
        String     description,
        List<String> genres,
        BigDecimal price,
        String     currency,
        Integer    totalCapacity,
        Instant    eventDate,
        String     venueId,
        MultipartFile coverImageFile,
        List<String> artistIds
) {}
